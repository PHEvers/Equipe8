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
import com.novacode.gmud.model.Timesheet;

@GmudDataJpaTest
class TimesheetRepositoryTest {

    @Autowired
    private TimesheetRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Timesheet por ID")
    void devePersistirEConsultarTimesheet() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Timesheet sheet = new Timesheet();
        sheet.setUser(user);
        sheet.setPeriodoInicio(LocalDate.of(2026, 6, 1));
        sheet.setPeriodoFim(LocalDate.of(2026, 6, 7));
        sheet.setStatus(Timesheet.StatusTimesheet.DRAFT);
        sheet.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Timesheet saved = repository.saveAndFlush(sheet);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Timesheet::getStatus, Timesheet::getPeriodoInicio)
                .containsExactly(Timesheet.StatusTimesheet.DRAFT, LocalDate.of(2026, 6, 1));
    }

    @Test
    @DisplayName("Deve filtrar timesheets submetidas via Specification")
    void deveFiltrarTimesheetsSubmetidas() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);

        Timesheet draft = new Timesheet();
        draft.setUser(user);
        draft.setPeriodoInicio(LocalDate.of(2026, 6, 1));
        draft.setPeriodoFim(LocalDate.of(2026, 6, 7));
        draft.setStatus(Timesheet.StatusTimesheet.DRAFT);
        draft.setCriadoEm(FIXED_NOW);
        repository.save(draft);

        Timesheet submitted = new Timesheet();
        submitted.setUser(user);
        submitted.setPeriodoInicio(LocalDate.of(2026, 6, 8));
        submitted.setPeriodoFim(LocalDate.of(2026, 6, 14));
        submitted.setStatus(Timesheet.StatusTimesheet.SUBMITTED);
        submitted.setSubmetidoEm(FIXED_NOW);
        submitted.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(submitted);

        // Stub

        // Act
        var enviadas = repository.findAll((root, q, cb) -> cb.equal(root.get("status"), Timesheet.StatusTimesheet.SUBMITTED));

        // Assert
        assertThat(enviadas).extracting(Timesheet::getId).containsExactly(submitted.getId());
    }

    @Test
    @DisplayName("Deve impedir timesheet duplicado para o mesmo usuário e período")
    void deveImpedirPeriodoDuplicado() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        LocalDate inicio = LocalDate.of(2026, 7, 1);
        LocalDate fim = LocalDate.of(2026, 7, 7);

        Timesheet t1 = new Timesheet();
        t1.setUser(user);
        t1.setPeriodoInicio(inicio);
        t1.setPeriodoFim(fim);
        t1.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(t1);

        Timesheet t2 = new Timesheet();
        t2.setUser(user);
        t2.setPeriodoInicio(inicio);
        t2.setPeriodoFim(fim);
        t2.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(t2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
