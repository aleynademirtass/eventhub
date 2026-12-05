package com.eventhub.backend.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String SEMA_ADI = "bearerAuth";

    @Bean
    public OpenAPI eventHubOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("EventHub API")
                        .description("Etkinlik ve bilet rezervasyon platformu REST API'si")
                        .version("1.0"))
                .addSecurityItem(new SecurityRequirement().addList(SEMA_ADI))
                .components(new Components().addSecuritySchemes(SEMA_ADI,
                        new SecurityScheme()
                                .name(SEMA_ADI)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}