package com.game.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI quizGameApi() {
        return new OpenAPI().info(new Info()
                .title("Multiplayer Quiz Game API")
                .description("Backend APIs and WebSocket endpoints for the multiplayer quiz system.")
                .version("v1"));
    }
}
