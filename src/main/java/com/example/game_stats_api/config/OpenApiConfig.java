package com.example.game_stats_api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Game Stats API")
                        .version("1.0.0")
                        .description("API REST que consome a Steam Web API e expõe dados de heróis, partidas e jogadores do **DOTA 2**.")
                        .contact(new Contact()
                                .name("Game Stats API")
                                .url("https://github.com"))
                        .license(new License()
                                .name("MIT License")));
    }
}
