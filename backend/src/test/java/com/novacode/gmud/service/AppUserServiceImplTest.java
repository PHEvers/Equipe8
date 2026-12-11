package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static com.novacode.gmud.service.ServiceTestSupport.executePredicateAndPage;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.AppUserRequestDto;
import com.novacode.gmud.dto.response.AppUserResponseDto;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.AppUserMapper;
import com.novacode.gmud.model.AppUser;
import com.novacode.gmud.repository.AppUserRepository;

@ExtendWith(MockitoExtension.class)
class AppUserServiceImplTest {

    @Mock private AppUserRepository repository;
    @Mock private AppUserMapper mapper;
    @InjectMocks private AppUserServiceImpl service;

    @Test
    void deveCriarUsuarioComMfaESecretConfigurado() {
        AppUserRequestDto request = org.mockito.Mockito.mock(AppUserRequestDto.class);
        AppUser user = new AppUser();
        user.setMfaEnabled(true);
        user.setTotpSecretEncrypted("encrypted-secret");
        AppUserResponseDto response = org.mockito.Mockito.mock(AppUserResponseDto.class);
        when(mapper.toModel(request)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponse(user)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(user);
    }

    @Test
    void deveRejeitarMfaSemSecretEImpedirPersistencia() {
        AppUserRequestDto request = org.mockito.Mockito.mock(AppUserRequestDto.class);
        AppUser user = new AppUser();
        user.setMfaEnabled(true);
        when(mapper.toModel(request)).thenReturn(user);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("appUser.mfa.secretRequired");
        verify(repository, never()).save(user);
    }

    @Test
    void deveRetornarErroQuandoAtualizaUsuarioInexistente() {
        UUID id = UUID.fromString("ea2a03f6-4318-44c1-8dae-c4b62d5f1401");
        when(repository.findById(id)).thenReturn(Optional.empty());
        AppUserRequestDto request = org.mockito.Mockito.mock(AppUserRequestDto.class);

        assertThatThrownBy(() -> service.update(id, request))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessage("appUser.notfound");
        verify(mapper, never()).updateModel(request, null);
    }

    @Test
    void deveListarUsuariosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        AppUser user = new AppUser();
        AppUserResponseDto response = mock(AppUserResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(user)));
        when(mapper.toResponse(user)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveAplicarFiltrosTextuaisERelacionaisEIgnorarValoresNulosOuVazios() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(executePredicateAndPage(pageable));
        UUID gestorId = UUID.fromString("00000000-0000-0000-0000-000000000131");

        Page<AppUserResponseDto> filtrados = service.findAll(pageable,
                " joao ", " email@exemplo.com ", " João Silva ", " desenvolvedor ", gestorId, true, true);
        Page<AppUserResponseDto> nulos = service.findAll(pageable,
                null, null, null, null, null, null, null);
        Page<AppUserResponseDto> emBranco = service.findAll(pageable,
                " ", "", " ", "", null, null, null);

        assertThat(filtrados).isEmpty();
        assertThat(nulos).isEmpty();
        assertThat(emBranco).isEmpty();
    }

    @Test
    void deveBuscarUsuarioExistenteEInformarAusencia() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000132");
        AppUser user = new AppUser();
        AppUserResponseDto response = mock(AppUserResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(user));
        when(mapper.toResponse(user)).thenReturn(response);
        assertThat(service.findById(id)).isSameAs(response);

        UUID ausente = UUID.fromString("00000000-0000-0000-0000-000000000133");
        when(repository.findById(ausente)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(ausente))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void devePermitirMfaDesativadoSemSegredoERejeitarSegredoEmBranco() {
        AppUserRequestDto request = mock(AppUserRequestDto.class);
        AppUser mfaDesativado = new AppUser();
        mfaDesativado.setMfaEnabled(false);
        AppUser segredoEmBranco = new AppUser();
        segredoEmBranco.setMfaEnabled(true);
        segredoEmBranco.setTotpSecretEncrypted("  ");
        AppUserResponseDto response = mock(AppUserResponseDto.class);
        when(mapper.toModel(request)).thenReturn(mfaDesativado, segredoEmBranco);
        when(repository.save(mfaDesativado)).thenReturn(mfaDesativado);
        when(mapper.toResponse(mfaDesativado)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("appUser.mfa.secretRequired");
    }

    @Test
    void deveAtualizarUsuarioComMfaValidoEExcluir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000134");
        AppUserRequestDto request = mock(AppUserRequestDto.class);
        AppUser user = new AppUser();
        user.setMfaEnabled(true);
        user.setTotpSecretEncrypted("encrypted-secret");
        AppUserResponseDto response = mock(AppUserResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(user));
        when(repository.save(user)).thenReturn(user);
        when(mapper.toResponse(user)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, user);
        service.delete(id);
        verify(repository).delete(user);
    }
}
