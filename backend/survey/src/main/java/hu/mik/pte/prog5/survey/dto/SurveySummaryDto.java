package hu.mik.pte.prog5.survey.dto;

import java.time.Instant;

public record SurveySummaryDto (
    Long id,
    String shareCode,
    String title,
    int version,
    boolean enabled,
    boolean expired,
    boolean hasPassword,
    Instant expiresAt,
    Integer maxResponses,
    long responseCount,
    Instant createdAt) {}
