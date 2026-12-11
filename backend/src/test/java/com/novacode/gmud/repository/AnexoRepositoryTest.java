package com.novacode.gmud.repository;

import static com.novacode.gmud.repository.RepositoryTestFixtures.FIXED_NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import com.novacode.gmud.model.Anexo;
import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Projeto;
import com.novacode.gmud.model.Tarefa;
import com.novacode.gmud.model.UnidadeNegocio;

@GmudDataJpaTest
class AnexoRepositoryTest {

    @Autowired
    private AnexoRepository repository;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("Deve persistir e consultar Anexo vinculado a Tarefa")
    void devePersistirEConsultarAnexo() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        UnidadeNegocio unidade = RepositoryTestFixtures.persistUnidade(em);
        Projeto projeto = RepositoryTestFixtures.persistProjeto(em, unidade);
        Tarefa tarefa = RepositoryTestFixtures.persistTarefa(em, projeto);

        Anexo anexo = new Anexo();
        anexo.setTarefa(tarefa);
        anexo.setEnviadoPor(user);
        anexo.setCategoria("EVIDENCIA");
        anexo.setNomeArquivo("evidencia.pdf");
        anexo.setUrlArmazenamento("s3://gmud/evidencias/evidencia.pdf");
        anexo.setMimeType("application/pdf");
        anexo.setTamanhoBytes(2048L);
        anexo.setCriadoEm(FIXED_NOW);

        // Stub

        // Act
        Anexo saved = repository.saveAndFlush(anexo);

        // Assert
        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .get()
                .extracting(Anexo::getNomeArquivo, Anexo::getCategoria)
                .containsExactly("evidencia.pdf", "EVIDENCIA");
    }

    @Test
    @DisplayName("Deve filtrar anexos por categoria e excluir anexo")
    void deveFiltrarEExcluirAnexo() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);

        Anexo a1 = new Anexo();
        a1.setEnviadoPor(user);
        a1.setCategoria("EVIDENCIA");
        a1.setNomeArquivo("a.png");
        a1.setUrlArmazenamento("s3://gmud/a.png");
        a1.setCriadoEm(FIXED_NOW);
        repository.save(a1);

        Anexo a2 = new Anexo();
        a2.setEnviadoPor(user);
        a2.setCategoria("CONTRATO");
        a2.setNomeArquivo("b.pdf");
        a2.setUrlArmazenamento("s3://gmud/b.pdf");
        a2.setCriadoEm(FIXED_NOW);
        repository.saveAndFlush(a2);

        // Stub

        // Act
        var contratos = repository.findAll((root, q, cb) -> cb.equal(root.get("categoria"), "CONTRATO"));
        repository.delete(a1);
        repository.flush();

        // Assert
        assertThat(contratos).extracting(Anexo::getNomeArquivo).containsExactly("b.pdf");
        assertThat(repository.existsById(a1.getId())).isFalse();
    }

    @Test
    @DisplayName("Deve rejeitar Anexo sem nomeArquivo obrigatório")
    void deveRejeitarSemNomeArquivo() {
        // Arrange
        AppUser user = RepositoryTestFixtures.persistUser(em);
        Anexo invalido = new Anexo();
        invalido.setEnviadoPor(user);
        invalido.setUrlArmazenamento("s3://gmud/sem-nome");
        invalido.setCriadoEm(FIXED_NOW);

        // Stub

        // Act & Assert
        assertThatThrownBy(() -> repository.saveAndFlush(invalido))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
