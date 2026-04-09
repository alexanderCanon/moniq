package com.moniq.api.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI moniqOpenApi() {
        SecurityScheme basicAuthScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("basic");

        return new OpenAPI()
                .info(new Info()
                        .title("MoniQ API")
                        .description("MVP backend for MoniQ internal admin operations")
                        .version("v1"))
                .components(new Components().addSecuritySchemes("basicAuth", basicAuthScheme))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}
