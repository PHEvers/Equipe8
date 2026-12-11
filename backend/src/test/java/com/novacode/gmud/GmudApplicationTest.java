package com.novacode.gmud;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mockStatic;

class GmudApplicationTest {

    @Test
    @DisplayName("Deve executar o método main da aplicação")
    void deveExecutarMetodoMain() {
        // Arrange
        String[] args = {};

        // Act & Assert
        try (var mockedSpring = mockStatic(SpringApplication.class)) {
            assertThatCode(() -> GmudApplication.main(args))
                    .doesNotThrowAnyException();

            mockedSpring.verify(() ->
                    SpringApplication.run(GmudApplication.class, args));
        }
    }

    @Test
    @DisplayName("Deve instanciar GmudApplication")
    void deveInstanciarAplicacao() {
        assertThatCode(GmudApplication::new)
                .doesNotThrowAnyException();
    }
}