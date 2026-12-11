package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.RiscoProjeto;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class RiscoProjetoRepositoryTest {

    @Autowired
    private RiscoProjetoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e buscar RiscoProjeto por ID")
    void devePersistirEBuscarRiscoProjeto() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        RiscoProjeto risco = new RiscoProjeto();
        risco.setProjeto(projeto);
        risco.setTitulo("Dependência externa crítica");
        risco.setImpacto("Atraso na entrega");
        risco.setCausaRaiz("DEPENDENCIA_EXTERNA");
        risco.setAcaoSugerida("Criar mock controlado");
        risco.setSeveridade(RiscoProjeto.SeveridadeRisco.ALTA);
        risco.setStatus(RiscoProjeto.StatusRisco.ABERTO);
        risco.setIdentificadoEm(FIXED_NOW);

        // Stub

        // Act
        RiscoProjeto saved = repository.saveAndFlush(risco);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(RiscoProjeto::getTitulo, RiscoProjeto::getSeveridade)
                .containsExactly("Dependência externa crítica", RiscoProjeto.SeveridadeRisco.ALTA);
    }

    @Test
    @DisplayName("Deve filtrar riscos abertos via Specification e excluir registro")
    void deveFiltrarEExcluirRiscoProjeto() {
        // Arrange
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);

        RiscoProjeto aberto = new RiscoProjeto();
        aberto.setProjeto(projeto);
        aberto.setTitulo("Risco Aberto");
        aberto.setImpacto("Alto");
        aberto.setCausaRaiz("RECURSO");
        aberto.setAcaoSugerida("Realocar equipe");
        aberto.setStatus(RiscoProjeto.StatusRisco.ABERTO);
        aberto.setIdentificadoEm(FIXED_NOW);
        repository.save(aberto);

        RiscoProjeto resolvido = new RiscoProjeto();
        resolvido.setProjeto(projeto);
        resolvido.setTitulo("Risco Resolvido");
        resolvido.setImpacto("Baixo");
        resolvido.setCausaRaiz("ESCOPO");
        resolvido.setAcaoSugerida("Alinhamento");
        resolvido.setStatus(RiscoProjeto.StatusRisco.RESOLVIDO);
        resolvido.setIdentificadoEm(FIXED_NOW);
        resolvido.setResolvidoEm(FIXED_NOW.plusDays(1));
        repository.saveAndFlush(resolvido);

        // Stub

        // Act
        var abertos = repository.findAll((root, q, cb) -> cb.equal(root.get("status"), RiscoProjeto.StatusRisco.ABERTO));
        repository.delete(resolvido);
        repository.flush();

        // Assert
        assertThat(abertos).extracting(RiscoProjeto::getTitulo).containsExactly("Risco Aberto");
        assertThat(repository.existsById(resolvido.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar RiscoProjeto sem campos obrigatórios")
    void deveRejeitarSemCamposObrigatorios() {
        // Arrange
        RiscoProjeto invalido = new RiscoProjeto();
        invalido.setTitulo("Sem projeto");

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
