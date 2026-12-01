package hu.mik.pte.prog5.survey.controller;

import hu.mik.pte.prog5.survey.auth.CurrentUser;
import hu.mik.pte.prog5.survey.dto.SurveyRequestDto;
import hu.mik.pte.prog5.survey.dto.SurveySummaryDto;
import hu.mik.pte.prog5.survey.dto.SurveyViewDto;
import hu.mik.pte.prog5.survey.service.SurveyService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/surveys")
public class SurveyController {

    public record EnabledRequest(@NotNull Boolean enabled) {}

    private final SurveyService service;
    private final CurrentUser currentUser;

    public SurveyController(SurveyService service, CurrentUser currentUser) {
        this.service = service;
        this.currentUser = currentUser;
    }

    @GetMapping
    List<SurveySummaryDto> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.listMine(currentUser.resolve(jwt));
    }

    @PostMapping
    ResponseEntity<SurveyViewDto> create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody SurveyRequestDto req) {
        SurveyViewDto view = service.create(currentUser.resolve(jwt), req);
        return ResponseEntity.created(URI.create("/api/surveys/" + view.id())).body(view);
    }

    @GetMapping("/{id}")
    SurveyViewDto get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.get(currentUser.resolve(jwt), id);
    }

    @PutMapping("/{id}")
    SurveyViewDto update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @Valid @RequestBody SurveyRequestDto req) {
        return service.update(currentUser.resolve(jwt), id, req);
    }

    @PatchMapping("/{id}/enabled")
    SurveyViewDto setEnabled(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
            @Valid @RequestBody EnabledRequest req) {
        return service.setEnabled(currentUser.resolve(jwt), id, req.enabled());
    }

    @PostMapping("/{id}/duplicate")
    ResponseEntity<SurveyViewDto> duplicate(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        SurveyViewDto view = service.duplicate(currentUser.resolve(jwt), id);
        return ResponseEntity.created(URI.create("/api/surveys/" + view.id())).body(view);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        service.delete(currentUser.resolve(jwt), id);
        return ResponseEntity.noContent().build();
    }
}
