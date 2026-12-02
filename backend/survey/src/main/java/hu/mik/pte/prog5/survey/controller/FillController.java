package hu.mik.pte.prog5.survey.controller;

import hu.mik.pte.prog5.survey.dto.AccessRequestDto;
import hu.mik.pte.prog5.survey.dto.FillSurveyDto;
import hu.mik.pte.prog5.survey.dto.SubmitResponseRequestDto;
import hu.mik.pte.prog5.survey.dto.SubmitResultDto;
import hu.mik.pte.prog5.survey.service.CurrentUserService;
import hu.mik.pte.prog5.survey.service.ResponseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Filling",
     description = "Opening a shared survey by its code and submitting a response")
@RestController
@RequestMapping("/api/fill/{code}")
public class FillController {

    private static final String PROBLEM = "application/problem+json";

    private final ResponseService responseService;
    private final CurrentUserService currentUserService;

    public FillController(ResponseService responseService, CurrentUserService currentUserService) {
        this.responseService = responseService;
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Open a shared survey",
               description = "Returns the public part of the survey and the user's previous answers, if any. "
                           + "The password is sent in the body so it does not end up in URLs or logs. "
                           + "A closed survey (disabled, expired or full) is still returned with open = false "
                           + "and the reason, so it can be shown read-only.")
    @ApiResponse(responseCode = "403",
                 description = "Missing or wrong password",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404",
                 description = "No survey with this code",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "200",
                 description = "OK",
                 useReturnTypeSchema = true)
    @PostMapping("/access")
    FillSurveyDto access(@AuthenticationPrincipal Jwt jwt,
                         @Parameter(description = "Share code", example = "k7m2pq9xra") @PathVariable String code,
                         @Valid @RequestBody(required = false) AccessRequestDto req) {
        return responseService.access(currentUserService.resolve(jwt), code, req == null ? null : req.password());
    }

    @Operation(summary = "Submit or edit my response",
               description = "Creates the user's response, or replaces it if the user has already answered "
                           + "(updated = true). Answers are validated against the current structure: required fields, "
                           + "types, maximum length, number range and valid options. The response limit counts "
                           + "only new respondents, so editing is allowed on a full survey.")
    @ApiResponse(responseCode = "400",
                 description = "Invalid answers, see the errors list (keyed by field id)",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "403",
                 description = "Missing or wrong password",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404",
                 description = "No survey with this code",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409",
                 description = "The survey is disabled, expired or full",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "200",
                 description = "OK",
                 useReturnTypeSchema = true)
    @PutMapping("/response")
    SubmitResultDto submit(@AuthenticationPrincipal Jwt jwt,
                           @Parameter(description = "Share code", example = "k7m2pq9xra") @PathVariable String code,
                           @Valid @RequestBody SubmitResponseRequestDto req) {
        return responseService.submit(currentUserService.resolve(jwt), code, req);
    }
}
