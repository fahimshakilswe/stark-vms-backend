package com.stark.vms.config;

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

@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Stark Vehicle Management System (VMS) API")
                        .description("REST API documentation for the Stark Vehicle Management System backend. " +
                                "All protected endpoints require a Bearer JWT token obtained via /api/v1/auth/login " +
                                "or /api/v1/auth/register. Standard responses wrap data inside ApiResponse<T>, " +
                                "and errors follow the unified ErrorResponse format.")
                        .version("1.0.0")
                        .contact(new Contact().name("Stark VMS Engineering").email("dev@starkvms.com"))
                        .license(new License().name("Proprietary")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local Development Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the JWT access token (without the 'Bearer ' prefix) obtained from /api/v1/auth/login or /api/v1/auth/register.")));
    }
}
