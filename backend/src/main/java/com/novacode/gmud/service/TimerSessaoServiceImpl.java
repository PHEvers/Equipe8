package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.TimerSessaoRequestDto;
import com.novacode.gmud.dto.response.TimerSessaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimerSessaoMapper;
import com.novacode.gmud.model.TimerSessao;
import com.novacode.gmud.repository.TimerSessaoRepository;

@Service
@Transactional
public class TimerSessaoServiceImpl implements TimerSessaoService {

    private final TimerSessaoRepository timerSessaoRepository;
    private final TimerSessaoMapper timerSessaoMapper;

    public TimerSessaoServiceImpl(
            TimerSessaoRepository timerSessaoRepository,
            TimerSessaoMapper timerSessaoMapper) {
        this.timerSessaoRepository = timerSessaoRepository;
        this.timerSessaoMapper = timerSessaoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimerSessaoResponseDto> findAll(Pageable pageable) {
        return timerSessaoRepository.findAll(pageable).map(timerSessaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimerSessaoResponseDto> findAll(
            Pageable pageable, UUID userId, UUID tarefaId, String status) {
        PredicateSpecification<TimerSessao> filtros = PredicateSpecification.unrestricted();

        if (userId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("user").get("id"), userId));
        }
        if (tarefaId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tarefa").get("id"), tarefaId));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }

        return timerSessaoRepository.findBy(filtros, query -> query.page(pageable))
                .map(timerSessaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TimerSessaoResponseDto findById(UUID id) {
        return timerSessaoMapper.toResponse(findEntityById(id));
    }

    @Override
    public TimerSessaoResponseDto create(TimerSessaoRequestDto dto) {
        TimerSessao entity = timerSessaoMapper.toModel(dto);
        validateFinalizacao(entity);
        return timerSessaoMapper.toResponse(timerSessaoRepository.save(entity));
    }

    @Override
    public TimerSessaoResponseDto update(UUID id, TimerSessaoRequestDto dto) {
        TimerSessao entity = findEntityById(id);
        timerSessaoMapper.updateModel(dto, entity);
        validateFinalizacao(entity);
        return timerSessaoMapper.toResponse(timerSessaoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        timerSessaoRepository.delete(findEntityById(id));
    }

    private TimerSessao findEntityById(UUID id) {
        return timerSessaoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("timerSessao.notfound", id));
    }

    private void validateFinalizacao(TimerSessao sessao) {
    	String status = sessao.getStatus() != null ? sessao.getStatus().name() : "";
        if (("RUNNING".equals(status) || "PAUSED".equals(status)) && sessao.getFinalizadoEm() != null) {
            throw new RegraDeNegocioException("timerSessao.finalizadoEmNaoPermitido");
        }
        if ("STOPPED".equals(status)) {
            if (sessao.getFinalizadoEm() == null) {
                throw new RegraDeNegocioException("timerSessao.finalizadoEmObrigatorio");
            }
            if (sessao.getIniciadoEm() != null && sessao.getFinalizadoEm().isBefore(sessao.getIniciadoEm())) {
                throw new RegraDeNegocioException("timerSessao.periodo.invalido");
            }
        }
    }
}