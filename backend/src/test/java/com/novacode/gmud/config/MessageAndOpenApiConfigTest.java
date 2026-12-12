package com.novacode.gmud.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

class MessageAndOpenApiConfigTest {

    @Test
    @DisplayName("Deve configurar fonte de mensagens UTF-8 sem fallback de locale do sistema")
    void deveConfigurarFonteDeMensagensUtf8SemFallbackDeLocaleDoSistema() {
        // Arrange
        MessageConfig config = new MessageConfig();

        // Stub

        // Act
        var source = (ReloadableResourceBundleMessageSource) config.messageSource();
        String message = source.getMessage("error.validation", null, Locale.of("pt", "BR"));
        String scopeMessage = source.getMessage("decisaoExecutiva.escopoExclusivo", null, Locale.of("pt", "BR"));

        // Assert
        assertThat(source.getBasenameSet()).containsExactly("classpath:messages");
        assertThat(scopeMessage).contains("exatamente um escopo");
        assertThat(message).isEqualTo("Dados informados são inválidos.");
        assertThatThrownBy(() -> source.getMessage("chave.inexistente", null, Locale.of("pt", "BR")))
                .isInstanceOf(NoSuchMessageException.class);
    }

    @Test
    @DisplayName("Deve resolver locale pt-BR por padrão e aceitar apenas idiomas suportados")
    void deveResolverLocalePtBrPorPadraoEAceitarIdiomasConfigurados() {
        // Arrange
        MessageConfig config = new MessageConfig();
        MockHttpServletRequest requestPadrao = new MockHttpServletRequest();
        MockHttpServletRequest requestEnUs = new MockHttpServletRequest();
        requestEnUs.addHeader("Accept-Language", "en-US");
        MockHttpServletRequest requestFrFr = new MockHttpServletRequest();
        requestFrFr.addHeader("Accept-Language", "fr-FR");
        MockHttpServletRequest requestNaoSuportado = new MockHttpServletRequest();
        requestNaoSuportado.addHeader("Accept-Language", "ja-JP");

        // Stub

        // Act
        var resolver = (AcceptHeaderLocaleResolver) config.localeResolver();

        // Assert
        assertThat(resolver.resolveLocale(requestPadrao)).isEqualTo(Locale.of("pt", "BR"));
        assertThat(resolver.resolveLocale(requestEnUs)).isEqualTo(Locale.of("en", "US"));
        assertThat(resolver.resolveLocale(requestFrFr)).isEqualTo(Locale.of("fr", "FR"));
        assertThat(resolver.resolveLocale(requestNaoSuportado)).isEqualTo(Locale.of("pt", "BR"));
        assertThat(resolver.getSupportedLocales()).containsExactly(
                Locale.of("pt", "BR"), Locale.of("en", "US"), Locale.of("es", "ES"),
                Locale.of("fr", "FR"), Locale.of("de", "DE"));
    }

    @Test
    @DisplayName("Deve publicar metadados completos da API no OpenAPI")
    void devePublicarMetadadosDaApi() {
        // Arrange
        OpenApiConfig config = new OpenApiConfig();

        // Stub

        // Act
        var openApi = config.gmudOpenApiConfig();

        // Assert
        assertThat(openApi.getInfo()).isNotNull();
        assertThat(openApi.getInfo().getTitle()).isEqualTo("GMUD API - Gestão de Mudanças");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("1.0.0");
        assertThat(openApi.getInfo().getDescription()).contains(
                "mudanças", "projetos", "equipes", "unidades de negócio", "alocações profissionais");
    }

    @Test
    @DisplayName("Publishes exactly-one decision scope in OpenAPI")
    void publishesDecisionScopeRule() {
        var requestSchema = new io.swagger.v3.oas.models.media.Schema<>().type("object");
        var openApi = new io.swagger.v3.oas.models.OpenAPI().components(
                new io.swagger.v3.oas.models.Components().addSchemas("DecisaoExecutivaRequestDto", requestSchema));

        new OpenApiConfig().decisionScopeContract().customise(openApi);

        assertThat(requestSchema.getDescription()).contains("exatamente um escopo");
        assertThat(requestSchema.getOneOf()).hasSize(4);
        assertThat(requestSchema.getOneOf()).extracting(schema -> schema.getRequired().getFirst())
                .containsExactly("unidadeNegocioId", "projetoId", "sobreposicaoId", "riscoId");
    }
}
