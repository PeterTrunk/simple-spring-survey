package hu.mik.pte.prog5.survey.dto;

import hu.mik.pte.prog5.survey.structure.SurveyStructure;

import java.time.Instant;

public record SurveyViewDto(
    Long id,
    String shareCode,
    String title,
    String description,
    String thankYouMessage,
    SurveyStructure structure,
    int version,
    boolean enabled,
    boolean anonymous,
    boolean hasPassword,
    Instant expiresAt,
    Integer maxResponses,
    long responseCount,
    Instant createdAt,
    Instant updatedAt) {}
