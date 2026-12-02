package hu.mik.pte.prog5.survey.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record SubmitResponseRequestDto(
    @Schema(description = "Required if the survey is password protected",
            example = "secret")
    @Size(max = 72)
    String password,

    @Schema(description = "Answers keyed by field id: text - string, number - number, "
                        + "single choice - string, multiple choice - array of strings",
            example = "{\"name\": \"Peter\", \"age\": 23, \"lang\": \"Java\", \"tools\": [\"Spring\"]}")
    @NotNull
    Map<String, Object> answers) {}