package com.rupa.complianceai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()

                // 🔐 Add security requirement
                .addSecurityItem(new SecurityRequirement().addList("BearerAuth"))

                // 🔐 Define the security scheme
                .components(
                        new io.swagger.v3.oas.models.Components()
                                .addSecuritySchemes(
                                        "BearerAuth",
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                )

                .info(new Info()
                        .title("Compliance AI - RAG Policy Engine API")
                        .version("1.0.0")
                        .description("API documentation for the Enterprise Policy Compliance AI system"));
    }
}
