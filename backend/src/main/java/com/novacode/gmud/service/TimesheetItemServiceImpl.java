package com.novacode.gmud.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.TimesheetItemRequestDto;
import com.novacode.gmud.dto.response.TimesheetItemResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimesheetItemMapper;
import com.novacode.gmud.model.TimesheetItem;
import com.novacode.gmud.repository.TimesheetItemRepository;

@Service
@Transactional
public class TimesheetItemServiceImpl implements TimesheetItemService {

    private final TimesheetItemRepository timesheetItemRepository;
    private final TimesheetItemMapper timesheetItemMapper;

    public TimesheetItemServiceImpl(
            TimesheetItemRepository timesheetItemRepository,
            TimesheetItemMapper timesheetItemMapper) {
        this.timesheetItemRepository = timesheetItemRepository;
        this.timesheetItemMapper = timesheetItemMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimesheetItemResponseDto> findAll(Pageable pageable) {
        return timesheetItemRepository.findAll(pageable).map(timesheetItemMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimesheetItemResponseDto> findAll(
            Pageable pageable,
            UUID timesheetId,
            UUID tarefaId,
            UUID projetoId,
            UUID contratoId,
            UUID unidadeNegocioId,
            LocalDate dataTrabalho,
            String atividade,
            String tipoJornada,
            String status,
            Boolean faturavel,
            Boolean pago,
            Boolean aprovado) {
        PredicateSpecification<TimesheetItem> filtros = PredicateSpecification.unrestricted();

        if (timesheetId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("timesheet").get("id"), timesheetId));
        }
        if (tarefaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tarefa").get("id"), tarefaId));
        }
        if (projetoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projeto").get("id"), projetoId));
        }
        if (contratoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("contrato").get("id"), contratoId));
        }
        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeNegocio").get("id"), unidadeNegocioId));
        }
        if (dataTrabalho != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("dataTrabalho"), dataTrabalho));
        }
        if (atividade != null && !atividade.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("atividade"), atividade.trim().toUpperCase()));
        }
        if (tipoJornada != null && !tipoJornada.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipoJornada"), tipoJornada.trim().toUpperCase()));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }
        if (faturavel != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("faturavel"), faturavel));
        }
        if (pago != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("pago"), pago));
        }
        if (aprovado != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("aprovado"), aprovado));
        }

        return timesheetItemRepository.findBy(filtros, query -> query.page(pageable))
                .map(timesheetItemMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TimesheetItemResponseDto findById(UUID id) {
        return timesheetItemMapper.toResponse(findEntityById(id));
    }

    @Override
    public TimesheetItemResponseDto create(TimesheetItemRequestDto dto) {
        TimesheetItem entity = timesheetItemMapper.toModel(dto);
        validateRegras(entity);
        return timesheetItemMapper.toResponse(timesheetItemRepository.save(entity));
    }

    @Override
    public TimesheetItemResponseDto update(UUID id, TimesheetItemRequestDto dto) {
        TimesheetItem entity = findEntityById(id);
        timesheetItemMapper.updateModel(dto, entity);
        validateRegras(entity);
        return timesheetItemMapper.toResponse(timesheetItemRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        timesheetItemRepository.delete(findEntityById(id));
    }

    private TimesheetItem findEntityById(UUID id) {
        return timesheetItemRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("timesheetItem.notfound", id));
    }

    private void validateRegras(TimesheetItem item) {
        int normais = item.getMinutosNormais() != null ? item.getMinutosNormais() : 0;
        int extras = item.getMinutosExtras() != null ? item.getMinutosExtras() : 0;
        int trabalhados = item.getMinutosTrabalhados() != null ? item.getMinutosTrabalhados() : 0;

        if (trabalhados <= 0 || normais + extras != trabalhados) {
            throw new RegraDeNegocioException("timesheetItem.minutos.inconsistentes");
        }
        if (Boolean.TRUE.equals(item.getPago())
                && (!Boolean.TRUE.equals(item.getAprovado()) || !Boolean.TRUE.equals(item.getFaturavel()))) {
            throw new RegraDeNegocioException("timesheetItem.pagamento.invalido");
        }
    }
}