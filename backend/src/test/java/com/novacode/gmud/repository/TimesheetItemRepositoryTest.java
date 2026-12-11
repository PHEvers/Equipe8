package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.Timesheet;
import com.novacode.gmud.model.TimesheetItem;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class TimesheetItemRepositoryTest {

    @Autowired
    private TimesheetItemRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar TimesheetItem por ID")
    void devePersistirEConsultarTimesheetItem() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Timesheet timesheet = RepositoryTestFixtures.persistTimesheet(em, user);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);

        TimesheetItem item = new TimesheetItem();
        item.setTimesheet(timesheet);
        item.setUnidadeNegocio(unidade);
        item.setProjeto(projeto);
        item.setTarefa(tarefa);
        item.setDataTrabalho(LocalDate.of(2026, 6, 2));
        item.setDescricao("Desenvolvimento de endpoints");
        item.setMinutosTrabalhados(240);
        item.setMinutosNormais(240);
        item.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        TimesheetItem saved = repository.saveAndFlush(item);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(TimesheetItem::getDescricao, TimesheetItem::getMinutosTrabalhados)
                .containsExactly("Desenvolvimento de endpoints", 240);
    }

    @Test
    @DisplayName("Deve filtrar itens faturáveis via Specification")
    void deveFiltrarItensFaturaveis() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Timesheet timesheet = RepositoryTestFixtures.persistTimesheet(em, user);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);

        TimesheetItem fat = new TimesheetItem();
        fat.setTimesheet(timesheet);
        fat.setUnidadeNegocio(unidade);
        fat.setDataTrabalho(LocalDate.of(2026, 6, 2));
        fat.setDescricao("Faturável");
        fat.setMinutosTrabalhados(120);
        fat.setFaturavel(true);
        fat.setCriadoEm(FIXED_NOW);
        repository.save(fat);

        TimesheetItem interno = new TimesheetItem();
        interno.setTimesheet(timesheet);
        interno.setUnidadeNegocio(unidade);
        interno.setDataTrabalho(LocalDate.of(2026, 6, 3));
        interno.setDescricao("Interno");
        interno.setMinutosTrabalhados(60);
        interno.setFaturavel(false);
        interno.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(interno);

        // Stub

        // Act
        var faturaveis = repository.findAll((root, q, cb) -> cb.isTrue(root.get("faturavel")));

        // Assert
        assertThat(faturaveis).extracting(TimesheetItem::getDescricao).containsExactly("Faturável");
    }

    @Test
    @DisplayName("Deve rejeitar TimesheetItem sem descrição obrigatória")
    void deveRejeitarSemDescricaoObrigatoria() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Timesheet timesheet = RepositoryTestFixtures.persistTimesheet(em, user);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);

        TimesheetItem invalido = new TimesheetItem();
        invalido.setTimesheet(timesheet);
        invalido.setUnidadeNegocio(unidade);
        invalido.setDataTrabalho(LocalDate.of(2026, 6, 2));
        invalido.setMinutosTrabalhados(60);
        invalido.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
