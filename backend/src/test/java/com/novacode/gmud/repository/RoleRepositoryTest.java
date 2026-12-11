package com.novacode.gmud.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.jdbc.Sql;

import com.novacode.gmud.model.Role;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=none",
        "spring.jpa.show-sql=false"
})
@Sql(statements = "CREATE TABLE IF NOT EXISTS role (id UUID PRIMARY KEY, role_name VARCHAR(255) NOT NULL UNIQUE, description VARCHAR(255), enabled BOOLEAN NOT NULL)")
class RoleRepositoryTest {

    @Autowired private RoleRepository repository;

    @Test
    void devePersistirEConsultarPapelPeloNome() {
        Role role = new Role(null, "ROLE_REVIEWER", "Revisor", true);
        Role saved = repository.saveAndFlush(role);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findByRoleName("ROLE_REVIEWER"))
                .get()
                .extracting(Role::getDescription)
                .isEqualTo("Revisor");
    }

    @Test
    void devePaginarOrdenarEFiltrarSomentePapeisHabilitados() {
        Role enabledB = repository.save(new Role(null, "ROLE_B", "B", true));
        repository.save(new Role(null, "ROLE_A", "A", true));
        Role disabled = repository.save(new Role(null, "ROLE_C", "C", false));
        repository.flush();

        var page = repository.findAll(PageRequest.of(0, 1, Sort.by("roleName").ascending()));
        var enabledRoles = repository.findAllByIdInAndEnabledTrue(Set.of(enabledB.getId(), disabled.getId()));

        assertThat(page).hasSize(1);
        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).extracting(Role::getRoleName).containsExactly("ROLE_A");
        assertThat(enabledRoles).extracting(Role::getRoleName).containsExactly("ROLE_B");
    }

    @Test
    void deveImpedirNomeDuplicadoNoBanco() {
        repository.saveAndFlush(new Role(null, "ROLE_UNIQUE", "Primeiro", true));

        assertThatThrownBy(() -> repository.saveAndFlush(
                new Role(null, "ROLE_UNIQUE", "Duplicado", true)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
