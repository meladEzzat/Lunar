package com.lunar.rocket.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rocketServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Rocket Monitoring System API")
                        .description("Event-driven API for tracking rocket states and missions")
                        .version("v1.0.0")
                        .contact(new Contact().name("Rocket Control Center")));
    }
}
