package com.novacode.gmud.config;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.novacode.gmud.security.AuditLoggingFilter;
import com.novacode.gmud.security.JwtAuthenticationFilter;
import com.novacode.gmud.security.JwtTokenProvider;
import com.novacode.gmud.service.AuditLogService;
import com.novacode.gmud.service.CustomUserDetailsService;

import jakarta.servlet.http.HttpServletRequest;

@WebMvcTest(controllers = SecurityConfigChainTest.TestEndpointsController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        AuditLoggingFilter.class,
        SecurityConfigChainTest.TestEndpointsController.class
})
class SecurityConfigChainTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private AuditLogService auditLogService;

    @Test
    @DisplayName("Deve permitir acesso anônimo às rotas públicas configuradas na cadeia de segurança")
    void devePermitirAcessoAnonimoAsRotasPublicas() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(get("/h2-console/login"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/webjars/swagger.js"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/actuator/health/liveness"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/login"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve responder preflight OPTIONS com cabeçalhos CORS para origem permitida")
    void deveResponderPreflightOptionsComCabecalhosCors() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(options("/api/v1/projetos")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    @DisplayName("Deve retornar 401 para rota protegida sem autenticação e sem criar sessão")
    void deveRetornar401ParaRotaProtegidaSemAutenticacao() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        var result = mockMvc.perform(get("/api/v1/projetos"))
                .andExpect(status().isUnauthorized())
                .andReturn();

        org.assertj.core.api.Assertions.assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("Deve restringir rotas /admin/** apenas para usuários com papel ADMIN")
    @WithMockUser(username = "usuario", roles = "USER")
    void deveNegarAcessoARotaAdminParaUsuarioSemPapelAdmin() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(get("/admin/painel"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/projetos"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve permitir rota /admin/** e método protegido com @PreAuthorize para ADMIN")
    @WithMockUser(username = "admin", roles = "ADMIN")
    void devePermitirRotaAdminEMetodoPreAuthorizeParaAdmin() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(get("/admin/painel"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/metodo-admin"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve negar método protegido por @PreAuthorize quando usuário não possuir ROLE_ADMIN")
    @WithMockUser(username = "usuario", roles = "USER")
    void deveNegarMetodoPreAuthorizeSemRoleAdmin() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(get("/api/v1/metodo-admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve autenticar via JwtAuthenticationFilter e registrar auditoria em mutação")
    void deveAutenticarViaJwtERegistrarAuditoriaEmMutacao() throws Exception {
        // Arrange
        var userDetails = User.withUsername("ana")
                .password("hash")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
                .build();

        // Stub
        when(jwtTokenProvider.resolveToken(org.mockito.ArgumentMatchers.any(HttpServletRequest.class)))
                .thenReturn("jwt-valido");
        when(jwtTokenProvider.validateAccessToken("jwt-valido")).thenReturn(true);
        when(jwtTokenProvider.getUsername("jwt-valido")).thenReturn("ana");
        when(customUserDetailsService.loadUserByUsername("ana")).thenReturn(userDetails);

        // Act & Assert
        mockMvc.perform(post("/api/v1/projetos")
                        .header("Authorization", "Bearer jwt-valido"))
                .andExpect(status().isOk());

        verify(auditLogService).record(eq("ana"), eq("POST"), eq("/api/v1/projetos"), anyInt());
    }

    @RestController
    static class TestEndpointsController {

        @GetMapping({
                "/h2-console/login",
                "/swagger-ui/index.html",
                "/swagger-ui.html",
                "/v3/api-docs",
                "/v3/api-docs/swagger-config",
                "/webjars/swagger.js",
                "/actuator/health",
                "/actuator/health/liveness",
                "/admin/painel",
                "/api/v1/projetos"
        })
        String okGet() {
            return "ok";
        }

        @PostMapping({"/api/v1/auth/login", "/api/v1/projetos"})
        String okPost() {
            return "ok";
        }

        @GetMapping("/api/v1/metodo-admin")
        @PreAuthorize("hasRole('ADMIN')")
        String metodoAdmin() {
            return "admin-ok";
        }
    }
}
