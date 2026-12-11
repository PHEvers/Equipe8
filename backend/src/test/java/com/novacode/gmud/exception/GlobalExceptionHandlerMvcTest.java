package com.novacode.gmud.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

class GlobalExceptionHandlerMvcTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        messageSource.setFallbackToSystemLocale(false);

        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        localeResolver.setDefaultLocale(Locale.of("pt", "BR"));

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ExceptionTriggerController())
                .setControllerAdvice(new GlobalExceptionHandler(messageSource))
                .setLocaleResolver(localeResolver)
                .build();
    }

    @Test
    @DisplayName("Deve despachar exceções de domínio e infraestrutura via RestControllerAdvice")
    void deveDespacharExcecoesViaRestControllerAdvice() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(get("/test-exceptions/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").value("Unidade gestora id-99 não encontrada."))
                .andExpect(jsonPath("$.dataHora").isNotEmpty());

        mockMvc.perform(get("/test-exceptions/business"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("A numeração inicial 10 deve ser menor ou igual à numeração final 5."));

        mockMvc.perform(get("/test-exceptions/integrity"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.erro").value("Conflict"));

        mockMvc.perform(get("/test-exceptions/auth"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/test-exceptions/disabled"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Usuário desativado: maria"));

        mockMvc.perform(get("/test-exceptions/denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(get("/test-exceptions/no-resource"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Rota /inexistente não encontrada."));

        mockMvc.perform(get("/test-exceptions/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.erro").value("Internal Server Error"));
    }

    @Test
    @DisplayName("Deve tratar erros de validação, JSON inválido, tipo de parâmetro e método HTTP via MockMvc")
    void deveTratarErrosDeRequisicaoHttpViaMockMvc() throws Exception {
        // Arrange

        // Stub

        // Act & Assert
        mockMvc.perform(post("/test-exceptions/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").exists());

        mockMvc.perform(post("/test-exceptions/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{json-malformado"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Corpo JSON inválido ou incompatível com o formato esperado."));

        mockMvc.perform(get("/test-exceptions/uuid/nao-e-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").value("Parâmetro 'id' inválido: 'nao-e-uuid'."));

        mockMvc.perform(delete("/test-exceptions/not-found"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.erro").value("Method Not Allowed"))
                .andExpect(jsonPath("$.mensagem").value("Método HTTP não suportado: DELETE."));
    }

    @RestController
    static class ExceptionTriggerController {

        @GetMapping("/test-exceptions/not-found")
        void notFound() {
            throw new RegistroNaoEncontradoException("unidadeGestora.notfound", "id-99");
        }

        @GetMapping("/test-exceptions/business")
        void business() {
            throw new RegraDeNegocioException("talao.faixa.invalida", 10, 5);
        }

        @GetMapping("/test-exceptions/integrity")
        void integrity() {
            throw new DataIntegrityViolationException("unique violation");
        }

        @GetMapping("/test-exceptions/auth")
        void auth() {
            throw new BadCredentialsException("bad");
        }

        @GetMapping("/test-exceptions/disabled")
        void disabled() {
            throw new DisabledException("maria");
        }

        @GetMapping("/test-exceptions/denied")
        void denied() {
            throw new AccessDeniedException("denied");
        }

        @GetMapping("/test-exceptions/no-resource")
        void noResource() throws NoResourceFoundException {
            throw new NoResourceFoundException(HttpMethod.GET, "/inexistente", "/inexistente");
        }

        @GetMapping("/test-exceptions/unexpected")
        void unexpected() {
            throw new RuntimeException("boom");
        }

        @GetMapping("/test-exceptions/uuid/{id}")
        String uuid(@PathVariable("id") UUID id) {
            return id.toString();
        }

        @PostMapping("/test-exceptions/validate")
        String validate(@Valid @RequestBody Payload payload) {
            return payload.nome();
        }
    }

    record Payload(@NotBlank(message = "nome obrigatório") String nome) {
    }
}
