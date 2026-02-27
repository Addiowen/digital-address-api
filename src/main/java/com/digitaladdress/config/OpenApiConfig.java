package com.digitaladdress.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Digital Address Kenya API")
                .description("""
                    GPS-based digital address infrastructure for East Africa.
                    Solve last-mile delivery problems with structured, verifiable addresses.
                    
                    **Authentication**: Include your API key in the `X-API-Key` header.
                    
                    **Base URL**: https://api.digitaladdress.ke
                    """)
                .version("v1.0.0")
                .contact(new Contact()
                    .name("Digital Address Kenya")
                    .email("api@digitaladdress.ke")
                    .url("https://digitaladdress.ke"))
                .license(new License()
                    .name("Proprietary")
                    .url("https://digitaladdress.ke/terms")))
            .servers(List.of(
                new Server().url("https://api.digitaladdress.ke").description("Production"),
                new Server().url("https://sandbox.digitaladdress.ke").description("Sandbox"),
                new Server().url("http://localhost:8080").description("Local Development")))
            .components(new Components()
                .addSecuritySchemes("ApiKeyAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.APIKEY)
                    .in(SecurityScheme.In.HEADER)
                    .name("X-API-Key")
                    .description("API key issued at tenant onboarding"))
                .addSecuritySchemes("BearerAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("JWT token obtained from POST /api/v1/admin/auth/login")));
    }
}
