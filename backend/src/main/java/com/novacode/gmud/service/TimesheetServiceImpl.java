package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.TimesheetRequestDto;
import com.novacode.gmud.dto.response.TimesheetResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimesheetMapper;
import com.novacode.gmud.model.Timesheet;
import com.novacode.gmud.repository.TimesheetRepository;

@Service
@Transactional
public class TimesheetServiceImpl implements TimesheetService {

    private final TimesheetRepository timesheetRepository;
    private final TimesheetMapper timesheetMapper;

    public TimesheetServiceImpl(
            TimesheetRepository timesheetRepository,
            TimesheetMapper timesheetMapper) {
        this.timesheetRepository = timesheetRepository;
        this.timesheetMapper = timesheetMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimesheetResponseDto> findAll(Pageable pageable) {
        return timesheetRepository.findAll(pageable).map(timesheetMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimesheetResponseDto> findAll(
            Pageable pageable,
            UUID userId,
            UUID aprovadoPorId,
            String status,
            LocalDate periodoInicioApos,
            LocalDate periodoFimAte) {
        PredicateSpecification<Timesheet> filtros = PredicateSpecification.unrestricted();

        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("user").get("id"), userId));
        }
        if (aprovadoPorId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("aprovadoPor").get("id"), aprovadoPorId));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }
        if (periodoInicioApos != null) {
            filtros = filtros.and((from, builder) ->
                    builder.greaterThanOrEqualTo(from.get("periodoInicio"), periodoInicioApos));
        }
        if (periodoFimAte != null) {
            filtros = filtros.and((from, builder) ->
                    builder.lessThanOrEqualTo(from.get("periodoFim"), periodoFimAte));
        }

        return timesheetRepository.findBy(filtros, query -> query.page(pageable))
                .map(timesheetMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TimesheetResponseDto findById(UUID id) {
        return timesheetMapper.toResponse(findEntityById(id));
    }

    @Override
    public TimesheetResponseDto create(TimesheetRequestDto dto) {
        Timesheet entity = timesheetMapper.toModel(dto);
        validateRegras(entity);
        return timesheetMapper.toResponse(timesheetRepository.save(entity));
    }

    @Override
    public TimesheetResponseDto update(UUID id, TimesheetRequestDto dto) {
        Timesheet entity = findEntityById(id);
        timesheetMapper.updateModel(dto, entity);
        validateRegras(entity);
        return timesheetMapper.toResponse(timesheetRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        timesheetRepository.delete(findEntityById(id));
    }

    private Timesheet findEntityById(UUID id) {
        return timesheetRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("timesheet.notfound", id));
    }

    private void validateRegras(Timesheet timesheet) {
        if (timesheet.getPeriodoInicio() != null
                && timesheet.getPeriodoFim() != null
                && timesheet.getPeriodoFim().isBefore(timesheet.getPeriodoInicio())) {
            throw new RegraDeNegocioException("timesheet.periodo.invalido");
        }
        String status = timesheet.getStatus() != null ? timesheet.getStatus().name() : "";
        if (!"DRAFT".equals(status) && timesheet.getSubmetidoEm() == null) {
            throw new RegraDeNegocioException("timesheet.submetidoEmObrigatorio");
        }
        if ("APPROVED".equals(status)
                && (timesheet.getAprovadoPor() == null || timesheet.getAprovadoEm() == null)) {
            throw new RegraDeNegocioException("timesheet.aprovacaoIncompleta");
        }
    }
}