package com.novacode.gmud.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ContratoTest {

    @Test
    @DisplayName("Deve aplicar valores padrão no construtor quando moeda e ativo forem nulos")
    void deveAplicarPadroesNoConstrutorQuandoNulos() {
        // Arrange
        UUID id = UUID.randomUUID();
        Cliente cliente = new Cliente();
        LocalDate inicio = LocalDate.of(2026, 1, 1);

        // Stub

        // Act
        Contrato contrato = new Contrato(
                id, cliente, "CTR-1", "Contrato", "CC-1",
                Contrato.ModeloCobranca.TIME_MATERIAL, inicio, null,
                BigDecimal.TEN, BigDecimal.ONE, BigDecimal.TEN,
                null, null, null);

        // Assert
        assertThat(contrato.getId()).isEqualTo(id);
        assertThat(contrato.getMoeda()).isEqualTo("BRL");
        assertThat(contrato.getAtivo()).isTrue();
        assertThat(contrato.getModeloCobranca()).isEqualTo(Contrato.ModeloCobranca.TIME_MATERIAL);
    }

    @Test
    @DisplayName("Deve preencher moeda, ativo e criadoEm no onCreate quando ausentes ou em branco")
    void devePreencherPadroesNoOnCreateQuandoAusentesOuEmBranco() {
        // Arrange
        Contrato nulo = new Contrato();
        nulo.setMoeda(null);
        nulo.setAtivo(null);
        nulo.setCriadoEm(null);

        Contrato emBranco = new Contrato();
        emBranco.setMoeda("   ");
        emBranco.setAtivo(false);
        OffsetDateTime existente = OffsetDateTime.of(2026, 5, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        emBranco.setCriadoEm(existente);

        // Stub

        // Act
        nulo.onCreate();
        emBranco.onCreate();

        // Assert
        assertThat(nulo.getMoeda()).isEqualTo("BRL");
        assertThat(nulo.getAtivo()).isTrue();
        assertThat(nulo.getCriadoEm()).isNotNull();

        assertThat(emBranco.getMoeda()).isEqualTo("BRL");
        assertThat(emBranco.getAtivo()).isFalse();
        assertThat(emBranco.getCriadoEm()).isEqualTo(existente);
    }

    @Test
    @DisplayName("Deve preservar moeda, ativo e criadoEm informados no onCreate")
    void devePreservarValoresInformadosNoOnCreate() {
        // Arrange
        Contrato contrato = new Contrato();
        contrato.setMoeda("USD");
        contrato.setAtivo(false);
        OffsetDateTime data = OffsetDateTime.of(2026, 6, 1, 12, 0, 0, 0, ZoneOffset.UTC);
        contrato.setCriadoEm(data);

        // Stub

        // Act
        contrato.onCreate();

        // Assert
        assertThat(contrato.getMoeda()).isEqualTo("USD");
        assertThat(contrato.getAtivo()).isFalse();
        assertThat(contrato.getCriadoEm()).isEqualTo(data);
    }
}
