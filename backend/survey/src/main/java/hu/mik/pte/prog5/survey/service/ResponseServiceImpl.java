package hu.mik.pte.prog5.survey.service;

import hu.mik.pte.prog5.survey.common.exception.ConflictException;
import hu.mik.pte.prog5.survey.common.exception.ForbiddenException;
import hu.mik.pte.prog5.survey.common.exception.NotFoundException;
import hu.mik.pte.prog5.survey.dto.*;
import hu.mik.pte.prog5.survey.entity.AppUser;
import hu.mik.pte.prog5.survey.entity.Survey;
import hu.mik.pte.prog5.survey.entity.SurveyResponse;
import hu.mik.pte.prog5.survey.repository.SurveyRepository;
import hu.mik.pte.prog5.survey.repository.SurveyResponseRepository;
import hu.mik.pte.prog5.survey.structure.AnswerValidator;
import hu.mik.pte.prog5.survey.structure.StructureCodec;
import hu.mik.pte.prog5.survey.structure.SurveyStructure;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ResponseServiceImpl implements ResponseService {

    private final SurveyRepository surveys;
    private final SurveyResponseRepository responses;
    private final StructureCodec codec;
    private final PasswordEncoder passwordEncoder;

    public ResponseServiceImpl(SurveyRepository surveys, SurveyResponseRepository responses,
                               StructureCodec codec, PasswordEncoder passwordEncoder) {
        this.surveys = surveys;
        this.responses = responses;
        this.codec = codec;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public FillSurveyDto access(AppUser user, String code, String password) {
        Survey s = surveys.findByShareCode(code)
            .orElseThrow(() -> new NotFoundException("A kérdőív nem található"));
        checkPassword(s, password);

        Optional<SurveyResponse> mine = responses.findBySurveyIdAndRespondentId(s.getId(), user.getId());
        String reason = closedReason(s, mine.isPresent());

        return new FillSurveyDto(
            s.getShareCode(), s.getTitle(), s.getDescription(),
            codec.parse(s.getStructure()), s.isAnonymous(),
            reason == null, reason,
            mine.map(r -> codec.parseAnswers(r.getAnswers())).orElse(null),
            mine.map(SurveyResponse::getSubmittedAt).orElse(null));
    }

    public SubmitResultDto submit(AppUser user, String code, SubmitResponseRequestDto req) {
        Survey s = surveys.findByShareCodeForUpdate(code)
            .orElseThrow(() -> new NotFoundException("A kérdőív nem található"));
        checkPassword(s, req.password());

        Optional<SurveyResponse> existing = responses.findBySurveyIdAndRespondentId(s.getId(), user.getId());
        String reason = closedReason(s, existing.isPresent());
        if (reason != null) {
            throw new ConflictException(reason);
        }

        SurveyStructure structure = codec.parse(s.getStructure());
        AnswerValidator.validate(structure, req.answers());
        String answersJson = codec.write(req.answers());

        SurveyResponse r;
        boolean updated = existing.isPresent();
        if (updated) {
            r = existing.get();
            r.setAnswers(answersJson);
            r.setStructureSnapshot(s.getStructure());
            r.setSurveyVersion(s.getVersion());
        } else {
            r = new SurveyResponse(s, user, answersJson);
        }
        responses.saveAndFlush(r);

        return new SubmitResultDto(r.getId(), updated, s.getThankYouMessage());
    }

    @Transactional(readOnly = true)
    public List<ResponseDetailDto> listForOwner(AppUser owner, Long surveyId) {
        Survey s = surveys.findById(surveyId)
            .filter(x -> x.isOwnedBy(owner))
            .orElseThrow(() -> new NotFoundException("A kérdőív nem található"));
        boolean hideNames = s.isAnonymous();
        return responses.findBySurveyIdOrderBySubmittedAtDesc(s.getId()).stream()
            .map(r -> toDetail(r, hideNames ? null : r.getRespondent().getUsername()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<MyResponseSummaryDto> listMine(AppUser user) {
        return responses.findByRespondentIdOrderBySubmittedAtDesc(user.getId()).stream()
            .map(r -> new MyResponseSummaryDto(
                r.getId(), r.getSurvey().getTitle(), r.getSurvey().getShareCode(),
                r.getSubmittedAt(), r.getUpdatedAt()))
            .toList();
    }

    @Transactional(readOnly = true)
    public ResponseDetailDto getMine(AppUser user, Long responseId) {
        SurveyResponse r = responses.findByIdAndRespondentId(responseId, user.getId())
            .orElseThrow(() -> new NotFoundException("A kitöltés nem található"));
        return toDetail(r, user.getUsername());
    }

    private void checkPassword(Survey s, String password) {
        if (s.getPasswordHash() == null) {
            return;
        }
        if (password == null || !passwordEncoder.matches(password, s.getPasswordHash())) {
            throw new ForbiddenException("Hibás vagy hiányzó jelszó");
        }
    }

    // null, ha a kérdőív fogad kitöltést ettől a felhasználótól
    private String closedReason(Survey s, boolean hasOwnResponse) {
        if (!s.isEnabled()) {
            return "A kérdőív jelenleg nem fogad kitöltést";
        }
        if (s.isExpired()) {
            return "A kérdőív lejárt";
        }
        if (!hasOwnResponse && s.getMaxResponses() != null
                && responses.countBySurveyId(s.getId()) >= s.getMaxResponses()) {
            return "A kérdőív betelt";
        }
        return null;
    }

    private ResponseDetailDto toDetail(SurveyResponse r, String respondentName) {
        return new ResponseDetailDto(
            r.getId(), respondentName, r.getSurveyVersion(),
            codec.parse(r.getStructureSnapshot()),
            codec.parseAnswers(r.getAnswers()),
            r.getSubmittedAt(), r.getUpdatedAt());
    }
}
