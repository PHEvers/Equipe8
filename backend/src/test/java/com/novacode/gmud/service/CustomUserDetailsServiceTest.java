package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.model.Role;
import com.novacode.gmud.model.UserRole;
import com.novacode.gmud.repository.AppUserRepository;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock private AppUserRepository repository;
    @InjectMocks private CustomUserDetailsService service;

    @Test
    void deveMapearSomentePapeisHabilitadosEManterEstadoDoUsuario() {
        Role activeRole = new Role();
        activeRole.setRoleName("ROLE_ADMIN");
        activeRole.setEnabled(true);
        Role disabledRole = new Role();
        disabledRole.setRoleName("ROLE_OLD");
        disabledRole.setEnabled(false);

        AppUser user = new AppUser();
        user.setUsername("maria");
        user.setPassword("hash");
        user.setEnabled(false);
        user.setRoles(List.of(userRole(activeRole), userRole(disabledRole), userRole(null)));
        when(repository.findByUsername("maria")).thenReturn(Optional.of(user));

        var details = service.loadUserByUsername("maria");

        assertThat(details.getUsername()).isEqualTo("maria");
        assertThat(details.getPassword()).isEqualTo("hash");
        assertThat(details.isEnabled()).isFalse();
        assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
    }

    @Test
    void deveManterUsuarioHabilitadoQuandoAtivo() {
        Role activeRole = new Role();
        activeRole.setRoleName("ROLE_USER");
        activeRole.setEnabled(true);

        AppUser user = new AppUser();
        user.setUsername("joao");
        user.setPassword("secret");
        user.setEnabled(true);
        user.setRoles(List.of(userRole(activeRole)));
        when(repository.findByUsername("joao")).thenReturn(Optional.of(user));

        var details = service.loadUserByUsername("joao");

        assertThat(details.isEnabled()).isTrue();
        assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoExiste() {
        when(repository.findByUsername("ausente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("ausente"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("ausente");
    }

    private UserRole userRole(Role role) {
        UserRole userRole = new UserRole();
        userRole.setRole(role);
        return userRole;
    }
}
