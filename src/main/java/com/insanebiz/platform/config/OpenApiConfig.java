package com.insanebiz.platform.config;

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
 * OpenAPI/Swagger configuration for API documentation.
 * Provides interactive API documentation at /swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local Development Server"),
                        new Server()
                                .url("https://api.insanebiz.com")
                                .description("Production Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(
                        new Components()
                                .addSecuritySchemes(securitySchemeName,
                                        new SecurityScheme()
                                                .name(securitySchemeName)
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                                .description("Enter JWT token obtained from /api/v1/auth/login endpoint")
                                )
                );
    }

    private Info apiInfo() {
        return new Info()
                .title("Insane Biz Platform API")
                .version("1.0.0")
                .description("""
                        # Insane Biz Platform - Multi-Tenant Business Platform
                        
                        A comprehensive multi-tenant business platform designed for MSME/SME segments.
                        
                        ## Features
                        - Multi-tenant architecture with complete data isolation
                        - Employee onboarding and management
                        - Organizational structure (Departments, Roles, Designations)
                        - Reporting manager and authorizer management
                        - Flexible permission system based on designation templates
                        - Comprehensive audit logging
                        - JWT-based authentication
                        
                        ## Authentication
                        Most endpoints require authentication. To authenticate:
                        1. Call POST /api/v1/auth/login with valid credentials
                        2. Copy the JWT token from the response
                        3. Click the "Authorize" button above and enter: Bearer <your-token>
                        4. All subsequent requests will include the authentication token
                        
                        ## Tenant Isolation
                        All tenant-scoped endpoints include {tid} (tenant ID) in the path.
                        Users can only access resources within their own tenant, except SuperAdmin users.
                        
                        ## Error Responses
                        All error responses follow a consistent format:
                        ```json
                        {
                          "errorCode": "ERROR_CODE",
                          "message": "Human-readable error message",
                          "timestamp": "2025-01-10T10:30:00Z",
                          "path": "/api/v1/endpoint"
                        }
                        ```
                        """)
                .contact(new Contact()
                        .name("Insane Biz Platform Team")
                        .email("support@insanebiz.com")
                        .url("https://www.insanebiz.com"))
                .license(new License()
                        .name("Proprietary")
                        .url("https://www.insanebiz.com/license"));
    }
}
