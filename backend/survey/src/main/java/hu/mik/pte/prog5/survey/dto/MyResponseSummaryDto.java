package hu.mik.pte.prog5.survey.dto;

import java.time.Instant;

public record MyResponseSummaryDto (
    Long id,
    String surveyTitle,
    String shareCode,
    Instant submittedAt,
    Instant updatedAt) {}
