package hu.mik.pte.prog5.survey.dto;

import jakarta.validation.constraints.Size;

public record AccessRequestDto(@Size(max = 72) String password) {}
