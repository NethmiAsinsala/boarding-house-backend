package com.bhms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String BASIC_AUTHENTICATION = "basicAuthentication";

    @Bean
    public OpenAPI boardingHouseOpenApi() {
        SecurityScheme basicAuthentication = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("basic");

        return new OpenAPI()
                .info(new Info()
                        .title("Boarding House Management System API")
                        .description("Backend API for the Boarding House Management System")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes(BASIC_AUTHENTICATION, basicAuthentication))
                .addSecurityItem(new SecurityRequirement()
                        .addList(BASIC_AUTHENTICATION));
    }
}
