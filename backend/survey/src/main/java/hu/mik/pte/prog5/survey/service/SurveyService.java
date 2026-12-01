package hu.mik.pte.prog5.survey.service;

import hu.mik.pte.prog5.survey.entity.AppUser;
import hu.mik.pte.prog5.survey.dto.SurveyRequestDto;
import hu.mik.pte.prog5.survey.dto.SurveySummaryDto;
import hu.mik.pte.prog5.survey.dto.SurveyViewDto;

import java.util.List;

public interface SurveyService {

    SurveyViewDto create(AppUser owner, SurveyRequestDto req);

    List<SurveySummaryDto> listMine(AppUser owner);

    SurveyViewDto get(AppUser owner, Long id);

    SurveyViewDto update(AppUser owner, Long id, SurveyRequestDto req);

    SurveyViewDto setEnabled(AppUser owner, Long id, boolean enabled);

    SurveyViewDto duplicate(AppUser owner, Long id);

    void delete(AppUser owner, Long id);
}
