package hu.mik.pte.prog5.survey.controller;

import hu.mik.pte.prog5.survey.entity.AppUser;
import hu.mik.pte.prog5.survey.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "User", description = "The signed-in user")
@RestController
public class CurrentUserController {
    private final CurrentUserService currentUserService;

    public CurrentUserController(CurrentUserService currentUserService){
        this.currentUserService = currentUserService;
    }

    @Operation(summary = "Get the signed-in user",
               description = "Returns the local user record linked to the Keycloak account. "
                           + "The record is created on the first authenticated request.")
    @GetMapping("/api/me")
    Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        AppUser user = currentUserService.resolve(jwt);
        return Map.of("id", user.getId(), "username", user.getUsername());
    }
}
