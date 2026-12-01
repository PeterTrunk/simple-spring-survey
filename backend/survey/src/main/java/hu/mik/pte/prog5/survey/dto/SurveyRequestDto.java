package hu.mik.pte.prog5.survey.dto;

import hu.mik.pte.prog5.survey.structure.SurveyStructure;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record SurveyRequestDto(
    @NotBlank @Size(max = 200) String title,
    @Size(max = 5000) String description,
    @Size(max = 5000) String thankYouMessage,
    @NotNull SurveyStructure structure,
    @Size(max = 72) String password,
    Boolean anonymous,
    Instant expiresAt,
    @Min(1) Integer maxResponses) {}

