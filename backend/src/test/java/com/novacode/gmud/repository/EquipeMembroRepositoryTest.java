package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Equipe;
import com.novacode.gmud.model.EquipeMembro;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class EquipeMembroRepositoryTest {

    @Autowired
    private EquipeMembroRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar EquipeMembro por ID")
    void devePersistirEBuscarEquipeMembro() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe equipe = RepositoryTestFixtures.persistEquipe(em, unidade);
        AppUser user = RepositoryTestFixtures.persistUser(em);

        EquipeMembro membro = new EquipeMembro();
        membro.setEquipe(equipe);
        membro.setUser(user);
        membro.setDataEntrada(LocalDate.of(2026, 5, 1));
        membro.setAtivo(true);

        // Stub

        // Act
        EquipeMembro saved = repository.saveAndFlush(membro);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(EquipeMembro::getDataEntrada, EquipeMembro::getAtivo)
                .containsExactly(LocalDate.of(2026, 5, 1), true);
    }

    @Test
    @DisplayName("Deve filtrar membros ativos da equipe via Specification")
    void deveFiltrarMembrosAtivos() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe equipe = RepositoryTestFixtures.persistEquipe(em, unidade);
        AppUser u1 = RepositoryTestFixtures.persistUser(em);
        AppUser u2 = RepositoryTestFixtures.persistUser(em);

        EquipeMembro ativo = new EquipeMembro();
        ativo.setEquipe(equipe);
        ativo.setUser(u1);
        ativo.setDataEntrada(LocalDate.of(2026, 5, 1));
        ativo.setAtivo(true);
        repository.save(ativo);

        EquipeMembro inativo = new EquipeMembro();
        inativo.setEquipe(equipe);
        inativo.setUser(u2);
        inativo.setDataEntrada(LocalDate.of(2026, 1, 1));
        inativo.setDataSaida(LocalDate.of(2026, 4, 30));
        inativo.setAtivo(false);
        repository.saveAndFlush(inativo);

        // Stub

        // Act
        var ativos = repository.findAll((root, q, cb) -> cb.and(
                cb.equal(root.get("equipe").get("id"), equipe.getId()),
                cb.isTrue(root.get("ativo"))));

        // Assert
        assertThat(ativos).hasSize(1);
        assertThat(ativos.get(0).getId()).isEqualTo(ativo.getId());
    }

    @Test
    @DisplayName("Deve impedir vínculo duplicado do mesmo usuário na mesma equipe")
    void deveImpedirMembroDuplicadoNaEquipe() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Equipe equipe = RepositoryTestFixtures.persistEquipe(em, unidade);
        AppUser user = RepositoryTestFixtures.persistUser(em);

        EquipeMembro m1 = new EquipeMembro();
        m1.setEquipe(equipe);
        m1.setUser(user);
        m1.setDataEntrada(LocalDate.of(2026, 5, 1));
        repository.saveAndFlush(m1);

        EquipeMembro m2 = new EquipeMembro();
        m2.setEquipe(equipe);
        m2.setUser(user);
        m2.setDataEntrada(LocalDate.of(2026, 5, 2));

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(m2))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
