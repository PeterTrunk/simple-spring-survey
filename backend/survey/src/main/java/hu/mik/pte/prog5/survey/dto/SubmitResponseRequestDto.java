package hu.mik.pte.prog5.survey.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record SubmitResponseRequestDto(
    @Size(max = 72) String password,
    @NotNull Map<String, Object> answers) {}