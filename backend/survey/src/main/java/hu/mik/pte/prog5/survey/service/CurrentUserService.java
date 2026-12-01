package hu.mik.pte.prog5.survey.service;

import hu.mik.pte.prog5.survey.entity.AppUser;
import org.springframework.security.oauth2.jwt.Jwt;

public interface CurrentUserService {

    AppUser resolve(Jwt jwt);
}
