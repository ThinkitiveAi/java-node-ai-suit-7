package com.healthfirst.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Provider Registration API")
                        .version("1.0")
                        .description("API for registering and authenticating healthcare providers. Includes /api/v1/provider/login endpoint for JWT-based login."));
    }
} 