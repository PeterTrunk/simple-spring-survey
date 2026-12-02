package hu.mik.pte.prog5.survey.dto;

import hu.mik.pte.prog5.survey.structure.SurveyStructure;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record SurveyRequestDto(
    @Schema(example = "Programming survey")
    @NotBlank
    @Size(max = 200)
    String title,

    @Schema(example = "A few questions about your tools")
    @Size(max = 5000)
    String description,

    @Schema(example = "Thank you!")
    @Size(max = 5000)
    String thankYouMessage,

    @NotNull
    SurveyStructure structure,

    @Schema(description = "null: unchanged, empty string: remove password, otherwise: new password",
            example = "secret")
    @Size(max = 72)
    String password,

    @Schema(description = "Hide respondent names from the owner")
    Boolean anonymous,

    @Schema(description = "After this moment no new responses or edits are accepted",
            example = "2026-12-31T23:59:00Z")
    Instant expiresAt,

    @Schema(description = "Maximum number of distinct respondents", example = "30")
    @Min(1)
    Integer maxResponses) {}

