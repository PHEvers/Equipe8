package com.novacode.gmud.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Locale;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.context.MessageSource;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock private MessageSource messageSource;
    @InjectMocks private GlobalExceptionHandler handler;

    @Test
    void deveMapearRegistroAusentePara404ComMensagemTraduzida() {
        Locale locale = Locale.forLanguageTag("pt-BR");
        when(messageSource.getMessage(eq("projeto.notfound"), any(Object[].class), eq("projeto.notfound"), eq(locale)))
                .thenReturn("Projeto não encontrado");

        var result = handler.tratarRegistroNaoEncontrado(
                new RegistroNaoEncontradoException("projeto.notfound", "id-1"), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody().status()).isEqualTo(404);
        assertThat(result.getBody().mensagem()).isEqualTo("Projeto não encontrado");
        assertThat(result.getBody().dataHora()).isNotNull();
    }

    @Test
    void deveMapearRegraDeNegocioPara400() {
        Locale locale = Locale.US;
        when(messageSource.getMessage(eq("tarefa.autoDependencia"), any(Object[].class), eq("tarefa.autoDependencia"), eq(locale)))
                .thenReturn("Self dependency is not allowed");

        var result = handler.tratarRegraDeNegocio(new RegraDeNegocioException("tarefa.autoDependencia"), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody().mensagem()).isEqualTo("Self dependency is not allowed");
    }

    @Test
    void deveMapearViolacaoDeIntegridadePara409() {
        Locale locale = Locale.US;
        when(messageSource.getMessage("error.data.integrity", null, locale)).thenReturn("Conflict");

        var result = handler.tratarViolacaoIntegridade(new DataIntegrityViolationException("duplicate"), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(result.getBody().status()).isEqualTo(409);
        assertThat(result.getBody().mensagem()).isEqualTo("Conflict");
    }

    @Test
    void deveMapearAcessoNegadoPara403() {
        Locale locale = Locale.US;
        when(messageSource.getMessage("auth.access.denied", null, locale)).thenReturn("Forbidden");

        var result = handler.tratarAcessoNegado(new AccessDeniedException("no"), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(result.getBody().mensagem()).isEqualTo("Forbidden");
    }

    @Test
    void deveMapearJsonInvalidoPara400() {
        Locale locale = Locale.US;
        when(messageSource.getMessage("error.json.invalid", null, locale)).thenReturn("Invalid JSON");

        var result = handler.tratarErroJsonInvalido(mock(HttpMessageNotReadableException.class), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody().mensagem()).isEqualTo("Invalid JSON");
    }

    @Test
    void deveMapearTipoDeParametroInvalidoPara400() {
        Locale locale = Locale.US;
        MethodArgumentTypeMismatchException exception = mock(MethodArgumentTypeMismatchException.class);
        when(exception.getName()).thenReturn("id");
        when(exception.getValue()).thenReturn("invalid");
        when(messageSource.getMessage(eq("error.parameter.invalid"), any(Object[].class), eq(locale)))
                .thenReturn("Invalid parameter");

        var result = handler.tratarErroTipoParametro(exception, locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody().mensagem()).isEqualTo("Invalid parameter");
    }

    @Test
    void deveMapearMetodoNaoSuportadoPara405() {
        Locale locale = Locale.US;
        HttpRequestMethodNotSupportedException exception = mock(HttpRequestMethodNotSupportedException.class);
        when(exception.getMethod()).thenReturn("TRACE");
        when(messageSource.getMessage(eq("error.method.not.supported"), any(Object[].class), eq(locale)))
                .thenReturn("Unsupported method");

        var result = handler.tratarMetodoNaoSuportado(exception, locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);
        assertThat(result.getBody().mensagem()).isEqualTo("Unsupported method");
    }

    @Test
    void deveMapearFalhaDeAutenticacaoPara401() {
        Locale locale = Locale.US;
        when(messageSource.getMessage("auth.authentication.failed", null, locale)).thenReturn("Unauthorized");

        var result = handler.tratarFalhaAutenticacao(new UsernameNotFoundException("missing"), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(result.getBody().mensagem()).isEqualTo("Unauthorized");
    }

    @Test
    void deveMapearUsuarioDesativadoPara401() {
        Locale locale = Locale.US;
        when(messageSource.getMessage(eq("error.user.disabled"), any(Object[].class), eq(locale)))
                .thenReturn("User disabled");

        var result = handler.tratarUsuarioDesativado(new DisabledException("inactive"), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(result.getBody().mensagem()).isEqualTo("User disabled");
    }

    @Test
    void deveMapearRotaNaoEncontradaPara404() {
        Locale locale = Locale.US;
        NoResourceFoundException exception = mock(NoResourceFoundException.class);
        when(exception.getResourcePath()).thenReturn("/missing");
        when(messageSource.getMessage(eq("error.resource.notfound"), any(Object[].class), eq(locale)))
                .thenReturn("Resource missing");

        var result = handler.tratarRotaNaoEncontrada(exception, locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(result.getBody().mensagem()).isEqualTo("Resource missing");
    }

    @Test
    void deveMapearErroInesperadoPara500() {
        Locale locale = Locale.US;
        when(messageSource.getMessage("error.internal", null, locale)).thenReturn("Internal error");

        var result = handler.tratarErroInesperado(new IllegalStateException("failure"), locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(result.getBody().mensagem()).isEqualTo("Internal error");
    }

    @Test
    void deveUsarMensagemGenericaQuandoValidacaoNaoTiverErrosDeCampo() {
        Locale locale = Locale.US;
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of());
        when(messageSource.getMessage("error.validation", null, locale)).thenReturn("Validation failed");

        var result = handler.tratarErroValidacao(exception, locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody().mensagem()).isEqualTo("Validation failed");
    }

    @Test
    void devePriorizarNotBlankEAgregarErrosPorCampo() {
        Locale locale = Locale.US;
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError sizeError = new FieldError("request", "nome", "", false,
                new String[]{"Size"}, null, "too long");
        FieldError blankError = new FieldError("request", "nome", "", false,
                new String[]{"NotBlank"}, null, "required");
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(sizeError, blankError));
        when(messageSource.getMessage(any(MessageSourceResolvable.class), eq(locale))).thenReturn("required");

        var result = handler.tratarErroValidacao(exception, locale);

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody().mensagem()).isEqualTo("nome: required");
    }

    @Test
    void deveSelecionarPrimeiroErroQuandoNaoHouverNotBlankEConcatenarCampos() {
        // Arrange
        Locale locale = Locale.US;
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError nomeSize = new FieldError("request", "nome", "ab", false,
                new String[]{"Size"}, null, "size invalid");
        FieldError nomePattern = new FieldError("request", "nome", "ab", false,
                new String[]{"Pattern"}, null, "pattern invalid");
        FieldError emailError = new FieldError("request", "email", "bad", false,
                new String[]{"Email"}, null, "email invalid");

        // Stub
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(nomeSize, nomePattern, emailError));
        when(messageSource.getMessage(nomeSize, locale)).thenReturn("size invalid");
        when(messageSource.getMessage(emailError, locale)).thenReturn("email invalid");

        // Act
        var result = handler.tratarErroValidacao(exception, locale);

        // Assert
        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(result.getBody().status()).isEqualTo(400);
        assertThat(result.getBody().erro()).isEqualTo("Bad Request");
        assertThat(result.getBody().mensagem()).isEqualTo("nome: size invalid; email: email invalid");
    }
}
