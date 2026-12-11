package com.novacode.gmud.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gmudOpenApiConfig() {
        return new OpenAPI()
                .info(new Info()
                        .title("GMUD API - Gestão de Mudanças")
                        .version("1.0.0")
                        .description("""
                                API corporativa para gerenciamento de mudanças,
                                projetos, equipes, unidades de negócio,
                                alocações profissionais e acompanhamento operacional.
                                """));
    }
}