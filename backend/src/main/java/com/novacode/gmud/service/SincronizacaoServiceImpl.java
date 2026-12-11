package com.novacode.gmud.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.SincronizacaoRequestDto;
import com.novacode.gmud.dto.response.SincronizacaoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.SincronizacaoMapper;
import com.novacode.gmud.model.Sincronizacao;
import com.novacode.gmud.repository.SincronizacaoRepository;

@Service
@Transactional
public class SincronizacaoServiceImpl implements SincronizacaoService {

    private final SincronizacaoRepository sincronizacaoRepository;
    private final SincronizacaoMapper sincronizacaoMapper;

    public SincronizacaoServiceImpl(
            SincronizacaoRepository sincronizacaoRepository,
            SincronizacaoMapper sincronizacaoMapper) {
        this.sincronizacaoRepository = sincronizacaoRepository;
        this.sincronizacaoMapper = sincronizacaoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SincronizacaoResponseDto> findAll(Pageable pageable) {
        return sincronizacaoRepository.findAll(pageable).map(sincronizacaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SincronizacaoResponseDto> findAll(
            Pageable pageable, UUID integracaoId, String status, Boolean comErros) {
        PredicateSpecification<Sincronizacao> filtros = PredicateSpecification.unrestricted();

        if (integracaoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("integracao").get("id"), integracaoId));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }
        if (comErros != null) {
            filtros = filtros.and((from, builder) -> comErros
                    ? builder.greaterThan(from.get("registrosComErro"), 0)
                    : builder.equal(from.get("registrosComErro"), 0));
        }

        return sincronizacaoRepository.findBy(filtros, query -> query.page(pageable))
                .map(sincronizacaoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public SincronizacaoResponseDto findById(UUID id) {
        return sincronizacaoMapper.toResponse(findEntityById(id));
    }

    @Override
    public SincronizacaoResponseDto create(SincronizacaoRequestDto dto) {
        Sincronizacao entity = sincronizacaoMapper.toModel(dto);
        validateConsistencia(entity);
        return sincronizacaoMapper.toResponse(sincronizacaoRepository.save(entity));
    }

    @Override
    public SincronizacaoResponseDto update(UUID id, SincronizacaoRequestDto dto) {
        Sincronizacao entity = findEntityById(id);
        sincronizacaoMapper.updateModel(dto, entity);
        validateConsistencia(entity);
        return sincronizacaoMapper.toResponse(sincronizacaoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        sincronizacaoRepository.delete(findEntityById(id));
    }

    private Sincronizacao findEntityById(UUID id) {
        return sincronizacaoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("sincronizacao.notfound", id));
    }

    private void validateConsistencia(Sincronizacao entity) {
        String status = entity.getStatus() != null ? entity.getStatus().name() : "";
        if ("CONCLUIDA".equals(status) || "ERRO".equals(status)) {
            if (entity.getFim() == null) {
                throw new RegraDeNegocioException("sincronizacao.fimObrigatorio");
            }
        }
        if (entity.getInicio() != null
                && entity.getFim() != null
                && entity.getFim().isBefore(entity.getInicio())) {
            throw new RegraDeNegocioException("sincronizacao.periodo.invalido");
        }
    }
}