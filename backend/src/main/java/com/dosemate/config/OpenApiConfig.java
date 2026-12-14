package com.dosemate.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Springdoc OpenAPI configuration.
 *
 * <p>Swagger UI is available at {@code /swagger-ui.html}.
 * OpenAPI JSON is at {@code /v3/api-docs}.
 *
 * <p>Protect the Swagger UI in production by restricting access via
 * network rules or the {@code springdoc.swagger-ui.enabled=false} property.
 */
@Configuration
public class OpenApiConfig {

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    private static final String SECURITY_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
            .info(apiInfo())
            .servers(List.of(
                new Server().url("/").description("Current server")
            ))
            .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME))
            .components(new Components()
                .addSecuritySchemes(SECURITY_SCHEME, bearerScheme())
            );
    }

    private Info apiInfo() {
        return new Info()
            .title("DoseMate API")
            .description("""
                DoseMate — Medication Reminder and Adherence Companion API.
                
                **Medical disclaimer:** DoseMate is a reminder and tracking tool only. \
                It does not provide medical advice, diagnosis, dosage recommendations, \
                or drug-interaction conclusions. Users must follow the instructions \
                of their healthcare professional.
                """)
            .version("1.0.0")
            .contact(new Contact()
                .name("DoseMate Team")
                .email("support@dosemate.app"))
            .license(new License()
                .name("Private — all rights reserved"));
    }

    private SecurityScheme bearerScheme() {
        return new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .description("JWT access token. Obtain from POST /api/v1/auth/login");
    }
}
