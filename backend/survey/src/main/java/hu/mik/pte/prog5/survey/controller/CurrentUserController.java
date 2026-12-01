package hu.mik.pte.prog5.survey.controller;

import hu.mik.pte.prog5.survey.entity.AppUser;
import hu.mik.pte.prog5.survey.service.CurrentUserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CurrentUserController {
    private final CurrentUserService currentUserService;

    public CurrentUserController(CurrentUserService currentUserService){
        this.currentUserService = currentUserService;
    }

    @GetMapping("/api/me")
    Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        AppUser user = currentUserService.resolve(jwt);
        return Map.of("id", user.getId(), "username", user.getUsername());
    }
}
