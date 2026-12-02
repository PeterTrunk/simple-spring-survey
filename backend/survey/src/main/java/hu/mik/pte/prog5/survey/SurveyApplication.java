package hu.mik.pte.prog5.survey;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
@OpenAPIDefinition(
	info = @Info(
			title = "Simple-Spring-Survey API",
			version = "v1",
			description = "Create and fill surveys",
			contact = @Contact(name = "Trunk Péter", email = "trunk.peter@edu.pte.hu"),
			license = @License(name = "MIT", url = "https://opensource.org/licenses/MIT")),
	security = @SecurityRequirement(name = "keycloak"))
@SecurityScheme(
	name = "keycloak",
	type = SecuritySchemeType.OAUTH2,
	description = "Sign in with Keycloak (Authorization Code + PKCE)",
	flows = @OAuthFlows(authorizationCode = @OAuthFlow(
		authorizationUrl = "${springdoc.oAuthFlow.authorizationUrl}",
		tokenUrl = "${springdoc.oAuthFlow.tokenUrl}",
		scopes = @OAuthScope(name = "openid", description = "OpenID Connect"))))
public class SurveyApplication {

	public static void main(String[] args) {
		SpringApplication.run(SurveyApplication.class, args);
	}

}
