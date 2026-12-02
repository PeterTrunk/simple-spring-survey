package hu.mik.pte.prog5.survey.controller;

import hu.mik.pte.prog5.survey.dto.MyResponseSummaryDto;
import hu.mik.pte.prog5.survey.dto.ResponseDetailDto;
import hu.mik.pte.prog5.survey.service.CurrentUserService;
import hu.mik.pte.prog5.survey.service.ResponseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Responses",
     description = "Viewing responses: as the survey owner, or as the respondent")
@RestController
public class ResponseController {

    private static final String PROBLEM = "application/problem+json";

    private final ResponseService responseService;
    private final CurrentUserService currentUserService;

    public ResponseController(ResponseService responseService, CurrentUserService currentUserService) {
        this.responseService = responseService;
        this.currentUserService = currentUserService;
    }
    @Operation(summary = "List responses to one of my surveys",
               description = "Owner only. Each response carries the structure it was given for. "
                           + "For an anonymous survey the respondent is null.")
    @ApiResponse(responseCode = "404",
                 description = "Not found or not owned by the user",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "200",
                 description = "OK",
                 useReturnTypeSchema = true)
    @GetMapping("/api/surveys/{id}/responses")
    List<ResponseDetailDto> forOwner(@AuthenticationPrincipal Jwt jwt,
                                     @Parameter(description = "Survey id") @PathVariable Long id) {
        return responseService.listForOwner(currentUserService.resolve(jwt), id);
    }

    @Operation(summary = "List my responses",
               description = "Surveys the user has filled in, newest first.")
    @GetMapping("/api/responses/mine")
    List<MyResponseSummaryDto> mine(@AuthenticationPrincipal Jwt jwt) {
        return responseService.listMine(currentUserService.resolve(jwt));
    }

    @Operation(summary = "Get one of my responses",
               description = "The answers together with the structure they were given for.")
    @ApiResponse(responseCode = "404",
                 description = "Not found or not the user's response",
                 content = @Content(mediaType = PROBLEM, schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "200",
                 description = "OK",
                 useReturnTypeSchema = true)
    @GetMapping("/api/responses/mine/{id}")
    ResponseDetailDto mineDetail(@AuthenticationPrincipal Jwt jwt,
                                 @Parameter(description = "Response id") @PathVariable Long id) {
        return responseService.getMine(currentUserService.resolve(jwt), id);
    }
}
