package hu.mik.pte.prog5.survey.controller;

import hu.mik.pte.prog5.survey.dto.MyResponseSummaryDto;
import hu.mik.pte.prog5.survey.dto.ResponseDetailDto;
import hu.mik.pte.prog5.survey.service.CurrentUserService;
import hu.mik.pte.prog5.survey.service.ResponseService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ResponseController {

    private final ResponseService responseService;
    private final CurrentUserService currentUserService;

    public ResponseController(ResponseService responseService, CurrentUserService currentUserService) {
        this.responseService = responseService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/api/surveys/{id}/responses")
    List<ResponseDetailDto> forOwner(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return responseService.listForOwner(currentUserService.resolve(jwt), id);
    }

    @GetMapping("/api/responses/mine")
    List<MyResponseSummaryDto> mine(@AuthenticationPrincipal Jwt jwt) {
        return responseService.listMine(currentUserService.resolve(jwt));
    }

    @GetMapping("/api/responses/mine/{id}")
    ResponseDetailDto mineDetail(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return responseService.getMine(currentUserService.resolve(jwt), id);
    }
}
