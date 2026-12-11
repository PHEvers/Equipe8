package com.novacode.gmud.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import com.novacode.gmud.config.JwtProperties;

import io.jsonwebtoken.JwtException;

class JwtTokenProviderTest {

    private JwtTokenProvider provider;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("stable-test-secret-with-at-least-32-bytes");
        properties.setExpirationMs(60_000);
        properties.setRefreshExpirationMs(120_000);
        provider = new JwtTokenProvider(properties);
    }

    @Test
    @DisplayName("Deve validar token de acesso e extrair usuário")
    void deveValidarTokenDeAcessoEExtrairUsuario() {
        // Arrange

        // Stub

        // Act
        String token = provider.createToken("ana", "ROLE_USER");

        // Assert
        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.validateAccessToken(token)).isTrue();
        assertThat(provider.validateRefreshToken(token)).isFalse();
        assertThat(provider.getUsername(token)).isEqualTo("ana");
    }

    @Test
    @DisplayName("Deve aceitar refresh token apenas como refresh token")
    void deveAceitarRefreshSomenteComoRefreshToken() {
        // Arrange

        // Stub

        // Act
        String token = provider.createRefreshToken("ana");

        // Assert
        assertThat(provider.validateToken(token)).isTrue();
        assertThat(provider.validateRefreshToken(token)).isTrue();
        assertThat(provider.validateAccessToken(token)).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar token nulo, em branco, malformado, expirado ou assinado com outra chave")
    void deveRejeitarTokenVazioMalformadoExpiradoOuAssinadoComOutraChave() {
        // Arrange
        JwtProperties otherProperties = new JwtProperties();
        otherProperties.setSecret("different-test-secret-with-at-least-32-bytes");
        otherProperties.setExpirationMs(60_000);
        otherProperties.setRefreshExpirationMs(120_000);
        String foreignToken = new JwtTokenProvider(otherProperties).createToken("ana", "ROLE_USER");

        JwtProperties expiredProperties = new JwtProperties();
        expiredProperties.setSecret("stable-test-secret-with-at-least-32-bytes");
        expiredProperties.setExpirationMs(-1_000);
        expiredProperties.setRefreshExpirationMs(-1_000);
        JwtTokenProvider expiredProvider = new JwtTokenProvider(expiredProperties);
        String expiredAccess = expiredProvider.createToken("ana", "ROLE_USER");
        String expiredRefresh = expiredProvider.createRefreshToken("ana");

        // Stub

        // Act & Assert
        assertThat(provider.validateToken(null)).isFalse();
        assertThat(provider.validateToken("  ")).isFalse();
        assertThat(provider.validateToken("not-a-jwt")).isFalse();
        assertThat(provider.validateToken(foreignToken)).isFalse();
        assertThat(provider.validateAccessToken(null)).isFalse();
        assertThat(provider.validateAccessToken(expiredAccess)).isFalse();
        assertThat(provider.validateRefreshToken(null)).isFalse();
        assertThat(provider.validateRefreshToken("not-a-jwt")).isFalse();
        assertThat(provider.validateRefreshToken(expiredRefresh)).isFalse();
        assertThatThrownBy(() -> provider.getUsername("not-a-jwt"))
                .isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> provider.getUsername(expiredAccess))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("Deve resolver apenas cabeçalho Authorization com esquema Bearer")
    void deveResolverApenasCabecalhoBearer() {
        // Arrange
        MockHttpServletRequest bearerRequest = new MockHttpServletRequest();
        bearerRequest.addHeader("Authorization", "Bearer abc.def.ghi");

        MockHttpServletRequest basicRequest = new MockHttpServletRequest();
        basicRequest.addHeader("Authorization", "Basic abc");

        MockHttpServletRequest withoutHeaderRequest = new MockHttpServletRequest();

        // Stub

        // Act & Assert
        assertThat(provider.resolveToken(bearerRequest)).isEqualTo("abc.def.ghi");
        assertThat(provider.resolveToken(basicRequest)).isNull();
        assertThat(provider.resolveToken(withoutHeaderRequest)).isNull();
    }
}
