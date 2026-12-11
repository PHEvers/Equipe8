package com.novacode.gmud.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.cors.CorsConfiguration;

import com.novacode.gmud.security.AuditLoggingFilter;
import com.novacode.gmud.security.JwtAuthenticationFilter;
import com.novacode.gmud.service.CustomUserDetailsService;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock private JwtAuthenticationFilter jwtFilter;
    @Mock private AuditLoggingFilter auditFilter;
    @Mock private CustomUserDetailsService userDetailsService;

    private SecurityConfig config;

    @BeforeEach
    void setUp() {
        config = new SecurityConfig(jwtFilter, auditFilter, userDetailsService);
    }

    @Test
    void deveConfigurarCorsApenasParaOrigensEVerbosPrevistos() {
        CorsConfiguration cors = config.corsConfigurationSource()
                .getCorsConfiguration(new org.springframework.mock.web.MockHttpServletRequest("GET", "/api/v1/test"));

        assertThat(cors).isNotNull();
        assertThat(cors.getAllowedOrigins()).containsExactly(
                "http://localhost:3000",
                "http://localhost:4200",
                "http://127.0.0.1:4200",
                "http://api-blog:80");
        assertThat(cors.getAllowedMethods()).containsExactly(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS");
        assertThat(cors.getAllowedHeaders()).containsExactly("*");
        assertThat(cors.getExposedHeaders()).containsExactly("Authorization");
        assertThat(cors.getAllowCredentials()).isTrue();
        assertThat(cors.getMaxAge()).isEqualTo(3600L);
    }

    @Test
    void deveFornecerEncoderBcryptCompatível() {
        PasswordEncoder encoder = config.passwordEncoder();
        String encoded = encoder.encode("segredo-fixo");

        assertThat(encoded).startsWith("$2");
        assertThat(encoder.matches("segredo-fixo", encoded)).isTrue();
        assertThat(encoder.matches("outro-segredo", encoded)).isFalse();
    }

    @Test
    void deveDesabilitarRegistroServletDoFiltroJwt() {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = config.jwtFilterServletRegistration();

        assertThat(registration.isEnabled()).isFalse();
        assertThat(registration.getFilter()).isSameAs(jwtFilter);
    }

    @Test
    void deveDesabilitarRegistroServletDoFiltroDeAuditoria() {
        FilterRegistrationBean<AuditLoggingFilter> registration = config.auditFilterServletRegistration();

        assertThat(registration.isEnabled()).isFalse();
        assertThat(registration.getFilter()).isSameAs(auditFilter);
    }

    @Test
    void deveObterAuthenticationManagerDaConfiguracaoSpring() throws Exception {
        AuthenticationConfiguration authenticationConfiguration = mock(AuthenticationConfiguration.class);
        AuthenticationManager manager = mock(AuthenticationManager.class);
        when(authenticationConfiguration.getAuthenticationManager()).thenReturn(manager);

        assertThat(config.authenticationManager(authenticationConfiguration)).isSameAs(manager);
        verify(authenticationConfiguration).getAuthenticationManager();
    }

    @Test
    void deveCriarProviderComEncoderSeguro() {
        var encoded = config.passwordEncoder().encode("senha-forte");
        var details = org.springframework.security.core.userdetails.User
                .withUsername("ana")
                .password(encoded)
                .roles("USER")
                .build();
        when(userDetailsService.loadUserByUsername("ana")).thenReturn(details);

        var provider = config.authenticationProvider();
        var auth = provider.authenticate(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken("ana", "senha-forte"));

        assertThat(provider).isNotNull();
        assertThat(auth.isAuthenticated()).isTrue();
        assertThat(auth.getName()).isEqualTo("ana");
    }
}
