package com.novacode.gmud.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import com.novacode.gmud.service.AuditLogService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

@ExtendWith(MockitoExtension.class)
class AuditLoggingFilterTest {

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private AuditLoggingFilter filter;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Não deve auditar rotas fora da API, métodos somente leitura nem endpoints de auditoria")
    void naoDeveAuditarRotasForaDaApiMetodosLeituraOuAuditoria() throws Exception {
        // Arrange
        MockHttpServletRequest foraApi = new MockHttpServletRequest("POST", "/actuator/health");
        MockHttpServletResponse respForaApi = new MockHttpServletResponse();
        MockHttpServletRequest metodoGet = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletResponse respGet = new MockHttpServletResponse();
        MockHttpServletRequest rotaAuditoria = new MockHttpServletRequest("POST", "/api/v1/auditoria/export");
        MockHttpServletResponse respAuditoria = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        // Stub

        // Act
        filter.doFilter(foraApi, respForaApi, chain);
        filter.doFilter(metodoGet, respGet, chain);
        filter.doFilter(rotaAuditoria, respAuditoria, chain);

        // Assert
        verify(chain).doFilter(foraApi, respForaApi);
        verify(chain).doFilter(metodoGet, respGet);
        verify(chain).doFilter(rotaAuditoria, respAuditoria);
        verifyNoInteractions(auditLogService);
    }

    @Test
    @DisplayName("Deve ignorar filtro para rotas fora de /api/v1/, leitura e /api/v1/auditoria")
    void deveIgnorarFiltroViaShouldNotFilterParaRotasNaoAuditaveis() {
        // Arrange
        MockHttpServletRequest foraApi = new MockHttpServletRequest("POST", "/actuator/health");
        MockHttpServletRequest leitura = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletRequest auditoria = new MockHttpServletRequest("DELETE", "/api/v1/auditoria/1");
        MockHttpServletRequest mutacaoApi = new MockHttpServletRequest("PATCH", "/api/v1/projetos/1");

        // Stub

        // Act & Assert
        assertThat(filter.shouldNotFilter(foraApi)).isTrue();
        assertThat(filter.shouldNotFilter(leitura)).isTrue();
        assertThat(filter.shouldNotFilter(auditoria)).isTrue();
        assertThat(filter.shouldNotFilter(mutacaoApi)).isFalse();
    }

    @Test
    @DisplayName("Deve registrar auditoria com usuário autenticado em requisições mutáveis da API")
    void deveRegistrarAuditoriaComUsuarioAutenticado() throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(201);
        FilterChain chain = mock(FilterChain.class);
        TestingAuthenticationToken auth = new TestingAuthenticationToken("carlos", "cred", "ROLE_USER");
        auth.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Stub

        // Act
        filter.doFilter(request, response, chain);

        // Assert
        verify(chain).doFilter(request, response);
        verify(auditLogService).record("carlos", "POST", "/api/v1/projetos", 201);
    }

    @Test
    @DisplayName("Deve registrar ator como anonymous quando não houver autenticação, não estiver autenticado ou for anônimo")
    void deveRegistrarAnonymousParaContextosNaoAutenticadosOuAnonimos() throws Exception {
        // Arrange
        FilterChain chain = mock(FilterChain.class);

        MockHttpServletRequest reqSemAuth = new MockHttpServletRequest("PUT", "/api/v1/tarefas/1");
        MockHttpServletResponse respSemAuth = new MockHttpServletResponse();
        respSemAuth.setStatus(401);

        MockHttpServletRequest reqNaoAutenticado = new MockHttpServletRequest("PATCH", "/api/v1/tarefas/1");
        MockHttpServletResponse respNaoAutenticado = new MockHttpServletResponse();
        respNaoAutenticado.setStatus(401);

        MockHttpServletRequest reqAnonimo = new MockHttpServletRequest("DELETE", "/api/v1/tarefas/1");
        MockHttpServletResponse respAnonimo = new MockHttpServletResponse();
        respAnonimo.setStatus(403);

        // Stub

        // Act
        SecurityContextHolder.clearContext();
        filter.doFilter(reqSemAuth, respSemAuth, chain);

        TestingAuthenticationToken unauthenticated = new TestingAuthenticationToken("nao-auth", "cred");
        unauthenticated.setAuthenticated(false);
        SecurityContextHolder.getContext().setAuthentication(unauthenticated);
        filter.doFilter(reqNaoAutenticado, respNaoAutenticado, chain);

        AnonymousAuthenticationToken anonymous = new AnonymousAuthenticationToken(
                "key", "anon", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
        SecurityContextHolder.getContext().setAuthentication(anonymous);
        filter.doFilter(reqAnonimo, respAnonimo, chain);

        // Assert
        verify(auditLogService).record("anonymous", "PUT", "/api/v1/tarefas/1", 401);
        verify(auditLogService).record("anonymous", "PATCH", "/api/v1/tarefas/1", 401);
        verify(auditLogService).record("anonymous", "DELETE", "/api/v1/tarefas/1", 403);
    }

    @Test
    @DisplayName("Deve registrar auditoria no bloco finally mesmo quando ocorrer exceção na cadeia")
    void deveRegistrarAuditoriaMesmoQuandoFilterChainLancarExcecao() throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/api/v1/projetos/10");
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(500);
        FilterChain chain = mock(FilterChain.class);
        TestingAuthenticationToken auth = new TestingAuthenticationToken("ana", "cred", "ROLE_ADMIN");
        auth.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(auth);

        // Stub
        doThrow(new ServletException("erro interno")).when(chain).doFilter(request, response);

        // Act & Assert
        assertThatThrownBy(() -> filter.doFilter(request, response, chain))
                .isInstanceOf(ServletException.class)
                .hasMessage("erro interno");
        verify(auditLogService).record("ana", "DELETE", "/api/v1/projetos/10", 500);
    }

    @Test
    @DisplayName("Não deve acionar AuditLogService quando requisição for ignorada pelo filtro")
    void naoDeveAcionarAuditLogServiceParaRequisicaoIgnorada() throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/projetos");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        // Stub

        // Act
        filter.doFilter(request, response, chain);

        // Assert
        verify(chain).doFilter(request, response);
        verifyNoInteractions(auditLogService);
    }
}
