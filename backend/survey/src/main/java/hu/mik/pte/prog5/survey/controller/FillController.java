package hu.mik.pte.prog5.survey.controller;

import hu.mik.pte.prog5.survey.dto.AccessRequestDto;
import hu.mik.pte.prog5.survey.dto.FillSurveyDto;
import hu.mik.pte.prog5.survey.dto.SubmitResponseRequestDto;
import hu.mik.pte.prog5.survey.dto.SubmitResultDto;
import hu.mik.pte.prog5.survey.service.CurrentUserService;
import hu.mik.pte.prog5.survey.service.ResponseService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fill/{code}")
public class FillController {

    private final ResponseService responseService;
    private final CurrentUserService currentUserService;

    public FillController(ResponseService responseService, CurrentUserService currentUserService) {
        this.responseService = responseService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/access")
    FillSurveyDto access(@AuthenticationPrincipal Jwt jwt, @PathVariable String code,
            @Valid @RequestBody(required = false) AccessRequestDto req) {
        return responseService.access(currentUserService.resolve(jwt), code, req == null ? null : req.password());
    }

    @PutMapping("/response")
    SubmitResultDto submit(@AuthenticationPrincipal Jwt jwt, @PathVariable String code,
            @Valid @RequestBody SubmitResponseRequestDto req) {
        return responseService.submit(currentUserService.resolve(jwt), code, req);
    }
}
