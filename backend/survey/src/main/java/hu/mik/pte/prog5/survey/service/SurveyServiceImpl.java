package hu.mik.pte.prog5.survey.service;

import hu.mik.pte.prog5.survey.entity.AppUser;
import hu.mik.pte.prog5.survey.common.exception.NotFoundException;
import hu.mik.pte.prog5.survey.common.exception.ValidationException;
import hu.mik.pte.prog5.survey.dto.SurveyRequestDto;
import hu.mik.pte.prog5.survey.dto.SurveySummaryDto;
import hu.mik.pte.prog5.survey.dto.SurveyViewDto;
import hu.mik.pte.prog5.survey.entity.Survey;
import hu.mik.pte.prog5.survey.repository.SurveyRepository;
import hu.mik.pte.prog5.survey.repository.SurveyResponseRepository;
import hu.mik.pte.prog5.survey.structure.StructureCodec;
import hu.mik.pte.prog5.survey.structure.StructureValidator;
import hu.mik.pte.prog5.survey.structure.SurveyStructure;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SurveyServiceImpl implements SurveyService {

    // TODO: Swagger API dokumentáció, órai még nincs fent és források kétesek.

    // Ne legyen benne a félreérthető karakter: 0/o vagy 1/l/i
    // Ha végül VPS-en hosztolom akkor demo is lehet belőle (vizsgán), ott (is) jó ha nincs félreértés ebből.
    private static final String CODE_ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789";
    private static final int CODE_LENGTH = 10; // Egyenlőre elég, keep it simple

    private final SurveyRepository surveys;
    private final SurveyResponseRepository responses;
    private final StructureCodec codec;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public SurveyServiceImpl(SurveyRepository surveys,
                             SurveyResponseRepository responses,
                             StructureCodec codec,
                             PasswordEncoder passwordEncoder) {
        this.surveys = surveys;
        this.responses = responses;
        this.codec = codec;
        this.passwordEncoder = passwordEncoder;
    }

    public SurveyViewDto create(AppUser owner, SurveyRequestDto req) {
        StructureValidator.validate(req.structure());
        Survey s = new Survey(owner, newShareCode(), req.title().trim(), codec.write(req.structure()));
        applySettings(s, req);
        applyPassword(s, req.password());
        surveys.saveAndFlush(s);
        return toView(s, 0);
    }

    @Transactional(readOnly = true)
    public List<SurveySummaryDto> listMine(AppUser owner) {
        List<Survey> list = surveys.findByOwnerIdOrderByCreatedAtDesc(owner.getId());
        Map<Long, Long> counts = list.isEmpty()
            ? Map.of()
            : responses.countBySurveyIds(list.stream().map(Survey::getId).toList()).stream()
            .collect(Collectors.toMap(
                SurveyResponseRepository.SurveyCount::getSurveyId,
                SurveyResponseRepository.SurveyCount::getCnt));
        return list.stream()
            .map(s -> new SurveySummaryDto(
                s.getId(), s.getShareCode(), s.getTitle(), s.getVersion(),
                s.isEnabled(), s.isExpired(), s.getPasswordHash() != null,
                s.getExpiresAt(), s.getMaxResponses(),
                counts.getOrDefault(s.getId(), 0L), s.getCreatedAt()))
            .toList();
    }

    @Transactional(readOnly = true)
    public SurveyViewDto get(AppUser owner, Long id) {
        Survey s = findOwned(owner, id);
        return toView(s, responses.countBySurveyId(s.getId()));
    }

    public SurveyViewDto update(AppUser owner, Long id, SurveyRequestDto req) {
        Survey s = findOwned(owner, id);
        StructureValidator.validate(req.structure());

        SurveyStructure current = codec.parse(s.getStructure());
        if (!current.equals(req.structure())) {
            s.setStructure(codec.write(req.structure()));
            s.setVersion(s.getVersion() + 1);
        }
        s.setTitle(req.title().trim());
        applySettings(s, req);
        applyPassword(s, req.password());

        surveys.saveAndFlush(s);
        return toView(s, responses.countBySurveyId(s.getId()));
    }

    public SurveyViewDto setEnabled(AppUser owner, Long id, boolean enabled) {
        Survey s = findOwned(owner, id);
        s.setEnabled(enabled);
        surveys.saveAndFlush(s);
        return toView(s, responses.countBySurveyId(s.getId()));
    }

    public SurveyViewDto duplicate(AppUser owner, Long id) {
        Survey src = findOwned(owner, id);
        String title = src.getTitle() + " (másolat)";
        if (title.length() > 200) {
            title = title.substring(0, 200);
        }
        Survey copy = new Survey(owner, newShareCode(), title, src.getStructure());
        copy.setDescription(src.getDescription());
        copy.setThankYouMessage(src.getThankYouMessage());
        copy.setAnonymous(src.isAnonymous());
        copy.setMaxResponses(src.getMaxResponses());
        copy.setPasswordHash(src.getPasswordHash());

        surveys.saveAndFlush(copy);
        return toView(copy, 0);
    }

    public void delete(AppUser owner, Long id) {
        // A válaszok az adatbázisban CASCADE miatt törlődnek
        surveys.delete(findOwned(owner, id));
    }

    private Survey findOwned(AppUser owner, Long id) {
        return surveys.findById(id)
            .filter(s -> s.isOwnedBy(owner))
            .orElseThrow(() -> new NotFoundException("A kérdőív nem található"));
    }

    private void applySettings(Survey s, SurveyRequestDto req) {
        s.setDescription(blankToNull(req.description()));
        s.setThankYouMessage(blankToNull(req.thankYouMessage()));
        s.setAnonymous(Boolean.TRUE.equals(req.anonymous()));
        s.setExpiresAt(req.expiresAt());
        s.setMaxResponses(req.maxResponses());
    }

    // null: nem változik, üres szöveg: jelszó törlése, egyébként új jelszó
    private void applyPassword(Survey s, String password) {
        if (password == null) {
            return;
        }
        if (password.isEmpty()) {
            s.setPasswordHash(null);
            return;
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ValidationException("password", "A jelszó legfeljebb 72 bájt lehet");
        }
        s.setPasswordHash(passwordEncoder.encode(password));
    }

    private String newShareCode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
            }
            String code = sb.toString();
            if (!surveys.existsByShareCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Nem sikerült egyedi megosztó kódot generálni");
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private SurveyViewDto toView(Survey s, long responseCount) {
        return new SurveyViewDto(
            s.getId(), s.getShareCode(), s.getTitle(), s.getDescription(), s.getThankYouMessage(),
            codec.parse(s.getStructure()), s.getVersion(), s.isEnabled(), s.isAnonymous(),
            s.getPasswordHash() != null, s.getExpiresAt(), s.getMaxResponses(),
            responseCount, s.getCreatedAt(), s.getUpdatedAt());
    }
}
