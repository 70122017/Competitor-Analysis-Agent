package com.competitor.analysis.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI competitorAnalysisOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Competitor Analysis Backend API")
                        .description("Spring Boot API for the AI driven competitor analysis agent system")
                        .version("v1")
                        .license(new License().name("Internal Demo")));
    }
}
