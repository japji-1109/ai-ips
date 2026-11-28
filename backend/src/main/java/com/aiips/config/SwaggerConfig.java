package com.aiips.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the OpenAPI 3 specification exposed at {@code /api-docs}
 * and rendered by Swagger UI at {@code /swagger-ui.html}.
 *
 * <p>A <em>Bearer</em> security scheme is registered so that callers can
 * paste a Firebase ID token into the Swagger UI "Authorize" dialog and
 * have it forwarded in every subsequent request.
 */
@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "BearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, bearerScheme()));
    }

    // ----- Helpers -----

    private Info apiInfo() {
        return new Info()
                .title("AI-IPS API")
                .description("""
                        REST API for the AI-powered Interview Preparation System (AI-IPS).
                        
                        Candidates can register, build profiles, start mock interview
                        sessions, submit audio answers, receive AI-generated feedback,
                        and track their performance over time. Administrators manage the
                        question bank and review all sessions.""")
                .version("1.0.0")
                .contact(new Contact()
                        .name("AI-IPS Team")
                        .email("support@ai-ips.dev"))
                .license(new License()
                        .name("MIT License")
                        .url("https://opensource.org/licenses/MIT"));
    }

    private SecurityScheme bearerScheme() {
        return new SecurityScheme()
                .name(SECURITY_SCHEME_NAME)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Firebase ID token obtained from the client SDK.");
    }
}
