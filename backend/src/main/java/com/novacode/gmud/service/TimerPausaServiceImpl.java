package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.TimerPausaRequestDto;
import com.novacode.gmud.dto.response.TimerPausaResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.TimerPausaMapper;
import com.novacode.gmud.model.TimerPausa;
import com.novacode.gmud.repository.TimerPausaRepository;

@Service
@Transactional
public class TimerPausaServiceImpl implements TimerPausaService {

    private final TimerPausaRepository timerPausaRepository;
    private final TimerPausaMapper timerPausaMapper;

    public TimerPausaServiceImpl(
            TimerPausaRepository timerPausaRepository,
            TimerPausaMapper timerPausaMapper) {
        this.timerPausaRepository = timerPausaRepository;
        this.timerPausaMapper = timerPausaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimerPausaResponseDto> findAll(Pageable pageable) {
        return timerPausaRepository.findAll(pageable).map(timerPausaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TimerPausaResponseDto> findAll(
            Pageable pageable, UUID timerSessaoId, Boolean emAndamento) {
        PredicateSpecification<TimerPausa> filtros = PredicateSpecification.unrestricted();

        if (timerSessaoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("timerSessao").get("id"), timerSessaoId));
        }
        if (emAndamento != null) {
            filtros = filtros.and((from, builder) -> emAndamento
                    ? builder.isNull(from.get("fim"))
                    : builder.isNotNull(from.get("fim")));
        }

        return timerPausaRepository.findBy(filtros, query -> query.page(pageable))
                .map(timerPausaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TimerPausaResponseDto findById(UUID id) {
        return timerPausaMapper.toResponse(findEntityById(id));
    }

    @Override
    public TimerPausaResponseDto create(TimerPausaRequestDto dto) {
        TimerPausa entity = timerPausaMapper.toModel(dto);
        validatePeriodo(entity);
        return timerPausaMapper.toResponse(timerPausaRepository.save(entity));
    }

    @Override
    public TimerPausaResponseDto update(UUID id, TimerPausaRequestDto dto) {
        TimerPausa entity = findEntityById(id);
        timerPausaMapper.updateModel(dto, entity);
        validatePeriodo(entity);
        return timerPausaMapper.toResponse(timerPausaRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        timerPausaRepository.delete(findEntityById(id));
    }

    private TimerPausa findEntityById(UUID id) {
        return timerPausaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("timerPausa.notfound", id));
    }

    private void validatePeriodo(TimerPausa pausa) {
        if (pausa.getInicio() != null
                && pausa.getFim() != null
                && !pausa.getFim().isAfter(pausa.getInicio())) {
            throw new RegraDeNegocioException("timerPausa.periodo.invalido");
        }
    }
}