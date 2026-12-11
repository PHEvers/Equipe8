package com.novacode.gmud.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CustomExceptionsTest {

    @Test
    @DisplayName("Deve preservar mensagem e causa em ArmazenamentoException")
    void devePreservarMensagemECausaEmArmazenamentoException() {
        // Arrange
        Throwable cause = new IOException("Falha de disco");

        // Stub

        // Act
        ArmazenamentoException exception = new ArmazenamentoException("Erro ao gravar arquivo", cause);

        // Assert
        assertThat(exception).isInstanceOf(RuntimeException.class);
        assertThat(exception.getMessage()).isEqualTo("Erro ao gravar arquivo");
        assertThat(exception.getCause()).isSameAs(cause);
    }

    @Test
    @DisplayName("Deve preservar mensagem em BusinessException")
    void devePreservarMensagemEmBusinessException() {
        // Arrange

        // Stub

        // Act
        BusinessException exception = new BusinessException("Operação de negócio inválida");

        // Assert
        assertThat(exception).isInstanceOf(RuntimeException.class);
        assertThat(exception.getMessage()).isEqualTo("Operação de negócio inválida");
    }

    @Test
    @DisplayName("Deve preservar chave e argumentos em RegistroNaoEncontradoException")
    void devePreservarChaveEArgumentosEmRegistroNaoEncontradoException() {
        // Arrange

        // Stub

        // Act
        RegistroNaoEncontradoException semArgs = new RegistroNaoEncontradoException("projeto.notfound");
        RegistroNaoEncontradoException comArgs = new RegistroNaoEncontradoException("projeto.notfound", "id-1", 42);

        // Assert
        assertThat(semArgs.getMessage()).isEqualTo("projeto.notfound");
        assertThat(semArgs.getMessageKey()).isEqualTo("projeto.notfound");
        assertThat(semArgs.getArgs()).isEmpty();

        assertThat(comArgs.getMessage()).isEqualTo("projeto.notfound");
        assertThat(comArgs.getMessageKey()).isEqualTo("projeto.notfound");
        assertThat(comArgs.getArgs()).containsExactly("id-1", 42);
    }

    @Test
    @DisplayName("Deve preservar chave e argumentos em RegraDeNegocioException")
    void devePreservarChaveEArgumentosEmRegraDeNegocioException() {
        // Arrange

        // Stub

        // Act
        RegraDeNegocioException semArgs = new RegraDeNegocioException("regra.violada");
        RegraDeNegocioException comArgs = new RegraDeNegocioException("talao.faixa.invalida", 10, 5);

        // Assert
        assertThat(semArgs.getMessage()).isEqualTo("regra.violada");
        assertThat(semArgs.getMessageKey()).isEqualTo("regra.violada");
        assertThat(semArgs.getArgs()).isEmpty();

        assertThat(comArgs.getMessage()).isEqualTo("talao.faixa.invalida");
        assertThat(comArgs.getMessageKey()).isEqualTo("talao.faixa.invalida");
        assertThat(comArgs.getArgs()).containsExactly(10, 5);
    }
}
