package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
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

import com.novacode.gmud.dto.request.MfaChallengeRequestDto;
import com.novacode.gmud.dto.response.MfaChallengeResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.mapper.MfaChallengeMapper;
import com.novacode.gmud.model.MfaChallenge;
import com.novacode.gmud.repository.MfaChallengeRepository;

@ExtendWith(MockitoExtension.class)
class MfaChallengeServiceImplTest {

    @Mock private MfaChallengeRepository repository;
    @Mock private MfaChallengeMapper mapper;
    @InjectMocks private MfaChallengeServiceImpl service;

    @Test
    void deveListarMfaChallengesPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        MfaChallenge challenge = new MfaChallenge();
        MfaChallengeResponseDto response = mock(MfaChallengeResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(challenge)));
        when(mapper.toResponse(challenge)).thenReturn(response);

        Page<MfaChallengeResponseDto> resultado = service.findAll(pageable);

        assertThat(resultado.getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosInformadosNaConsultaPaginada() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, MfaChallenge> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        UUID unidadeId = UUID.fromString("00000000-0000-0000-0000-000000000011");
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<MfaChallenge> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });

        Page<MfaChallengeResponseDto> resultado = service.findAll(pageable,
                unidadeId, " totp ", 3);

        assertThat(resultado).isEmpty();
        verify(repository).findBy(any(PredicateSpecification.class), any());
    }

    @Test
    void deveRetornarPaginaVaziaQuandoNaoExistiremMfaChallenges() {
        Pageable pageable = PageRequest.of(0, 10);
        when(repository.findBy(any(PredicateSpecification.class), any())).thenReturn(Page.empty(pageable));

        assertThat(service.findAll(pageable, null, " ", null)).isEmpty();
    }

    @Test
    void deveBuscarMfaChallengePorId() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000012");
        MfaChallenge challenge = new MfaChallenge();
        MfaChallengeResponseDto response = mock(MfaChallengeResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(challenge));
        when(mapper.toResponse(challenge)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);
    }

    @Test
    void deveInformarQuandoMfaChallengeNaoExistir() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000013");
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(RegistroNaoEncontradoException.class)
                .hasMessageContaining("mfaChallenge.notfound");
    }

    @Test
    void deveCriarMfaChallengeConvertendoEArmazenandoOsDados() {
        MfaChallengeRequestDto request = mock(MfaChallengeRequestDto.class);
        MfaChallenge challenge = new MfaChallenge();
        MfaChallengeResponseDto response = mock(MfaChallengeResponseDto.class);
        when(mapper.toModel(request)).thenReturn(challenge);
        when(repository.save(challenge)).thenReturn(challenge);
        when(mapper.toResponse(challenge)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(challenge);
    }

    @Test
    void deveAtualizarMfaChallengeExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000014");
        MfaChallengeRequestDto request = mock(MfaChallengeRequestDto.class);
        MfaChallenge challenge = new MfaChallenge();
        MfaChallengeResponseDto response = mock(MfaChallengeResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(challenge));
        when(repository.save(challenge)).thenReturn(challenge);
        when(mapper.toResponse(challenge)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, challenge);
        verify(repository).save(challenge);
    }

    @Test
    void deveExcluirMfaChallengeExistente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000015");
        MfaChallenge challenge = new MfaChallenge();
        when(repository.findById(id)).thenReturn(Optional.of(challenge));

        service.delete(id);

        verify(repository).delete(challenge);
    }
}

