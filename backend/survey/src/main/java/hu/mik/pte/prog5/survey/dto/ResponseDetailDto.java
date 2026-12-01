package hu.mik.pte.prog5.survey.dto;

import hu.mik.pte.prog5.survey.structure.SurveyStructure;

import java.time.Instant;
import java.util.Map;

public record ResponseDetailDto (
    Long id,
    String respondent, // névtelen kérdőívnél a készítő null-t kap
    int surveyVersion,
    SurveyStructure structure, // a kitöltéskori szerkezet
    Map<String, Object> answers,
    Instant submittedAt,
    Instant updatedAt) {}
