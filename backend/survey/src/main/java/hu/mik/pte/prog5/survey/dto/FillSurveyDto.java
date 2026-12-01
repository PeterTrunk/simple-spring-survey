package hu.mik.pte.prog5.survey.dto;

import hu.mik.pte.prog5.survey.structure.SurveyStructure;

import java.time.Instant;
import java.util.Map;

public record FillSurveyDto(
    String shareCode,
    String title,
    String description,
    SurveyStructure structure,
    boolean anonymous,
    boolean open,
    String closedReason,
    Map<String, Object> myAnswers,
    Instant mySubmittedAt) {}
