package com.novacode.gmud.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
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

    @Bean
    public OpenApiCustomizer decisionScopeContract() {
        return openApi -> {
            Schema<?> decisionRequest = openApi.getComponents() == null
                    ? null
                    : openApi.getComponents().getSchemas().get("DecisaoExecutivaRequestDto");
            if (decisionRequest == null) return;

            decisionRequest.setDescription(
                    "Informe exatamente um escopo: unidadeNegocioId, projetoId, sobreposicaoId ou riscoId.");
            decisionRequest.setOneOf(List.of(
                    requiredScope("unidadeNegocioId"),
                    requiredScope("projetoId"),
                    requiredScope("sobreposicaoId"),
                    requiredScope("riscoId")));
        };
    }

    private Schema<?> requiredScope(String field) {
        return new Schema<>().type("object").addRequiredItem(field);
    }
}
