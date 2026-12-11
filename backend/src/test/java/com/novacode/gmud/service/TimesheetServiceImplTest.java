package com.novacode.gmud.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;

import com.novacode.gmud.dto.request.TimesheetRequestDto;
import com.novacode.gmud.dto.response.TimesheetResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimesheetMapper;
import com.novacode.gmud.model.Timesheet;
import com.novacode.gmud.repository.TimesheetRepository;

@ExtendWith(MockitoExtension.class)
class TimesheetServiceImplTest {

    @Mock private TimesheetRepository repository;
    @Mock private TimesheetMapper mapper;
    @InjectMocks private TimesheetServiceImpl service;

    @Test
    void deveRejeitarPeriodoInvertido() {
        Timesheet sheet = new Timesheet();
        sheet.setPeriodoInicio(LocalDate.parse("2026-05-10"));
        sheet.setPeriodoFim(LocalDate.parse("2026-05-01"));
        TimesheetRequestDto request = mock(TimesheetRequestDto.class);
        when(mapper.toModel(request)).thenReturn(sheet);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheet.periodo.invalido");
        verify(repository, never()).save(sheet);
    }

    @Test
    void deveExigirDataDeSubmissaoParaTimesheetEnviado() {
        Timesheet sheet = new Timesheet();
        sheet.setStatus(Timesheet.StatusTimesheet.SUBMITTED);
        TimesheetRequestDto request = mock(TimesheetRequestDto.class);
        when(mapper.toModel(request)).thenReturn(sheet);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheet.submetidoEmObrigatorio");
        verify(repository, never()).save(sheet);
    }

    @Test
    void deveExigirDadosDeAprovacaoParaTimesheetAprovado() {
        Timesheet sheet = new Timesheet();
        sheet.setStatus(Timesheet.StatusTimesheet.APPROVED);
        sheet.setSubmetidoEm(java.time.OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        TimesheetRequestDto request = mock(TimesheetRequestDto.class);
        when(mapper.toModel(request)).thenReturn(sheet);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheet.aprovacaoIncompleta");
    }

    @Test
    void deveListarTimesheetsPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Timesheet entity = new Timesheet();
        TimesheetResponseDto response = mock(TimesheetResponseDto.class);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findAll(pageable).getContent()).containsExactly(response);
    }

    @Test
    void deveExecutarFiltrosDaConsulta() {
        Pageable pageable = PageRequest.of(0, 10);
        From<?, Timesheet> from = mock(From.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder builder = mock(CriteriaBuilder.class);
        when(repository.findBy(any(PredicateSpecification.class), any()))
                .thenAnswer(invocation -> {
                    PredicateSpecification<Timesheet> filtros = invocation.getArgument(0);
                    filtros.toPredicate(from, builder);
                    return Page.empty(pageable);
                });
        UUID userId = UUID.fromString("00000000-0000-0000-0000-000000000111");

        assertThat(service.findAll(pageable, userId, userId, " submitted ",
                LocalDate.parse("2026-01-01"), LocalDate.parse("2026-12-31"))).isEmpty();
    }

    @Test
    void deveCriarTimesheetRascunhoValido() {
        TimesheetRequestDto request = mock(TimesheetRequestDto.class);
        Timesheet entity = new Timesheet();
        entity.setStatus(Timesheet.StatusTimesheet.DRAFT);
        entity.setPeriodoInicio(LocalDate.parse("2026-05-01"));
        entity.setPeriodoFim(LocalDate.parse("2026-05-31"));
        TimesheetResponseDto response = mock(TimesheetResponseDto.class);
        when(mapper.toModel(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        verify(repository).save(entity);
    }

    @Test
    void deveBuscarTimesheetERejeitarIdAusente() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000112");
        Timesheet entity = new Timesheet();
        TimesheetResponseDto response = mock(TimesheetResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.findById(id)).isSameAs(response);

        UUID missing = UUID.fromString("00000000-0000-0000-0000-000000000113");
        when(repository.findById(missing)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(missing))
                .isInstanceOf(RegistroNaoEncontradoException.class);
    }

    @Test
    void deveAtualizarEExcluirTimesheetValido() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000114");
        Timesheet entity = new Timesheet();
        entity.setStatus(Timesheet.StatusTimesheet.DRAFT);
        TimesheetRequestDto request = mock(TimesheetRequestDto.class);
        TimesheetResponseDto response = mock(TimesheetResponseDto.class);
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        assertThat(service.update(id, request)).isSameAs(response);
        verify(mapper).updateModel(request, entity);
        service.delete(id);
        verify(repository).delete(entity);
    }

    @Test
    void deveAceitarTimesheetSubmetidoComDataEValidarAprovacaoCompleta() {
        TimesheetRequestDto request = mock(TimesheetRequestDto.class);
        Timesheet submitted = new Timesheet();
        submitted.setStatus(Timesheet.StatusTimesheet.SUBMITTED);
        submitted.setSubmetidoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        Timesheet approved = new Timesheet();
        approved.setStatus(Timesheet.StatusTimesheet.APPROVED);
        approved.setSubmetidoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        approved.setAprovadoPor(new com.novacode.gmud.model.AppUser());
        approved.setAprovadoEm(OffsetDateTime.parse("2026-05-13T10:00:00Z"));
        TimesheetResponseDto response = mock(TimesheetResponseDto.class);
        when(mapper.toModel(request)).thenReturn(submitted, approved);
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toResponse(any())).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void deveValidarCaminhosAlternativosDePeriodoStatusEAprovacao() {
        TimesheetRequestDto request = mock(TimesheetRequestDto.class);
        TimesheetResponseDto response = mock(TimesheetResponseDto.class);

        Timesheet semInicio = new Timesheet();
        semInicio.setStatus(Timesheet.StatusTimesheet.DRAFT);
        semInicio.setPeriodoFim(LocalDate.parse("2026-05-31"));

        Timesheet comInicioSemFim = new Timesheet();
        comInicioSemFim.setStatus(Timesheet.StatusTimesheet.DRAFT);
        comInicioSemFim.setPeriodoInicio(LocalDate.parse("2026-05-01"));

        Timesheet statusNulo = new Timesheet();
        statusNulo.setStatus(null);
        statusNulo.setSubmetidoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));

        Timesheet approvedSemData = new Timesheet();
        approvedSemData.setStatus(Timesheet.StatusTimesheet.APPROVED);
        approvedSemData.setSubmetidoEm(OffsetDateTime.parse("2026-05-12T10:00:00Z"));
        approvedSemData.setAprovadoPor(new com.novacode.gmud.model.AppUser());

        when(mapper.toModel(request)).thenReturn(semInicio, comInicioSemFim, statusNulo, approvedSemData);
        when(repository.save(any(Timesheet.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any(Timesheet.class))).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThat(service.create(request)).isSameAs(response);
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessage("timesheet.aprovacaoIncompleta");
    }
}
