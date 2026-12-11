package com.novacode.gmud.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.novacode.gmud.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock private JwtTokenProvider tokenProvider;
    @Mock private CustomUserDetailsService userDetailsService;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveAutenticarUsuarioAtivoComTokenValido() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider, userDetailsService);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("Authorization", "Bearer token-valido");
        when(tokenProvider.resolveToken(request)).thenReturn("token-valido");
        when(tokenProvider.validateAccessToken("token-valido")).thenReturn(true);
        when(tokenProvider.getUsername("token-valido")).thenReturn("joao");
        UserDetails details = User.withUsername("joao").password("hash")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER"))).build();
        when(userDetailsService.loadUserByUsername("joao")).thenReturn(details);
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo("joao");
        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .extracting("authority").containsExactly("ROLE_USER");
        verify(chain).doFilter(request, response);
    }

    @Test
    void deveContinuarSemAutenticarQuandoTokenInvalido() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider, userDetailsService);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(tokenProvider.resolveToken(request)).thenReturn("ruim");
        when(tokenProvider.validateAccessToken("ruim")).thenReturn(false);
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void deveContinuarSemAutenticarQuandoCabecalhoAuthorizationAusente() throws Exception {
        // Arrange
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider, userDetailsService);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        // Stub
        when(tokenProvider.resolveToken(request)).thenReturn(null);

        // Act
        filter.doFilter(request, response, chain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(tokenProvider, never()).validateAccessToken(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(userDetailsService);
        verify(chain).doFilter(request, response);
    }

    @Test
    void naoDeveAutenticarUsuarioDesabilitadoMesmoComTokenValido() throws Exception {
        // Arrange
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider, userDetailsService);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("Authorization", "Bearer token-desativado");
        UserDetails disabledDetails = User.withUsername("inativo")
                .password("hash")
                .disabled(true)
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();
        FilterChain chain = mock(FilterChain.class);

        // Stub
        when(tokenProvider.resolveToken(request)).thenReturn("token-desativado");
        when(tokenProvider.validateAccessToken("token-desativado")).thenReturn(true);
        when(tokenProvider.getUsername("token-desativado")).thenReturn("inativo");
        when(userDetailsService.loadUserByUsername("inativo")).thenReturn(disabledDetails);

        // Act
        filter.doFilter(request, response, chain);

        // Assert
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(request, response);
    }

    @Test
    void deveIgnorarPreflightOptions() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider, userDetailsService);
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        verify(tokenProvider, never()).resolveToken(request);
        verify(chain).doFilter(request, response);
    }

    @Test
    void deveLimparContextoSeUsuarioDoTokenNaoExiste() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider, userDetailsService);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        request.addHeader("Authorization", "Bearer token");
        when(tokenProvider.resolveToken(request)).thenReturn("token");
        when(tokenProvider.validateAccessToken("token")).thenReturn(true);
        when(tokenProvider.getUsername("token")).thenReturn("sumido");
        when(userDetailsService.loadUserByUsername("sumido"))
                .thenThrow(new UsernameNotFoundException("sumido"));
        FilterChain chain = mock(FilterChain.class);
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.TestingAuthenticationToken("old", "old"));

        filter.doFilter(request, response, chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(chain).doFilter(request, response);
    }

    @Test
    void naoDeveFiltrarRotasPublicasEDeDocumentacao() throws Exception {
        JwtAuthenticationFilter filter = new JwtAuthenticationFilter(tokenProvider, userDetailsService);

        assertSkipped(filter, "/api/v1/auth/login");
        assertSkipped(filter, "/swagger-ui/index.html");
        assertSkipped(filter, "/v3/api-docs");
        assertSkipped(filter, "/h2-console/login");
        MockHttpServletRequest protectedRequest = new MockHttpServletRequest("GET", "/api/v1/projetos");
        filter.doFilter(protectedRequest, new MockHttpServletResponse(), mock(FilterChain.class));
        verify(tokenProvider).resolveToken(protectedRequest);
    }

    private void assertSkipped(JwtAuthenticationFilter filter, String uri) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", uri);
        filter.doFilter(request, new MockHttpServletResponse(), mock(FilterChain.class));
        verify(tokenProvider, never()).resolveToken(request);
    }
}
