package com.novacode.gmud.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class JwtPropertiesTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(JwtPropertiesTestConfig.class);

    @BeforeAll
    static void inicializarValidador() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void encerrarValidador() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }

    @Test
    @DisplayName("Deve vincular propriedades válidas de JWT no contexto Spring")
    void deveVincularPropriedadesValidasDeJwtNoContextoSpring() {
        // Arrange
        String secret = "chave-secreta-segura-com-mais-de-32-caracteres";

        // Stub

        // Act & Assert
        contextRunner
                .withPropertyValues(
                        "jwt.secret=" + secret,
                        "jwt.expiration-ms=900000",
                        "jwt.refresh-expiration-ms=2592000000"
                )
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    JwtProperties properties = context.getBean(JwtProperties.class);
                    assertThat(properties.getSecret()).isEqualTo(secret);
                    assertThat(properties.getExpirationMs()).isEqualTo(900_000L);
                    assertThat(properties.getRefreshExpirationMs()).isEqualTo(2_592_000_000L);
                });
    }

    @Test
    @DisplayName("Deve falhar ao iniciar contexto quando propriedades JWT violarem validação")
    void deveFalharAoIniciarContextoQuandoPropriedadesJwtViolaresValidacao() {
        // Arrange

        // Stub

        // Act & Assert
        contextRunner
                .withPropertyValues(
                        "jwt.secret=curta",
                        "jwt.expiration-ms=0",
                        "jwt.refresh-expiration-ms=-10"
                )
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    @DisplayName("Deve aprovar validação quando todos os campos de JwtProperties forem válidos")
    void deveAprovarValidacaoQuandoTodosOsCamposForemValidos() {
        // Arrange
        JwtProperties properties = new JwtProperties();
        properties.setSecret("segredo-valido-com-pelo-menos-32-bytes");
        properties.setExpirationMs(60_000L);
        properties.setRefreshExpirationMs(120_000L);

        // Stub

        // Act
        Set<ConstraintViolation<JwtProperties>> violations = validator.validate(properties);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("Deve rejeitar secret em branco e menor que 32 caracteres")
    void deveRejeitarSecretEmBrancoEMenorQueTrintaEDoisCaracteres() {
        // Arrange
        JwtProperties blankSecret = new JwtProperties();
        blankSecret.setSecret("   ");
        blankSecret.setExpirationMs(60_000L);
        blankSecret.setRefreshExpirationMs(120_000L);

        JwtProperties shortSecret = new JwtProperties();
        shortSecret.setSecret("secret-curta");
        shortSecret.setExpirationMs(60_000L);
        shortSecret.setRefreshExpirationMs(120_000L);

        // Stub

        // Act
        Set<ConstraintViolation<JwtProperties>> blankViolations = validator.validate(blankSecret);
        Set<ConstraintViolation<JwtProperties>> shortViolations = validator.validate(shortSecret);

        // Assert
        assertThat(blankViolations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("secret");
        assertThat(shortViolations)
                .extracting(v -> v.getPropertyPath().toString())
                .contains("secret");
    }

    @Test
    @DisplayName("Deve rejeitar tempos de expiração nulos ou negativos")
    void deveRejeitarTemposDeExpiracaoNulosOuNegativos() {
        // Arrange
        JwtProperties properties = new JwtProperties();
        properties.setSecret("segredo-valido-com-pelo-menos-32-bytes");
        properties.setExpirationMs(0L);
        properties.setRefreshExpirationMs(-5L);

        // Stub

        // Act
        Set<ConstraintViolation<JwtProperties>> violations = validator.validate(properties);

        // Assert
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("expirationMs", "refreshExpirationMs");
    }

    @Configuration
    @EnableConfigurationProperties(JwtProperties.class)
    static class JwtPropertiesTestConfig {
    }
}
