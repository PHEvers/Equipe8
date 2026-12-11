package com.novacode.gmud.service;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.DecisaoExecutivaRequestDto;
import com.novacode.gmud.dto.response.DecisaoExecutivaResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.DecisaoExecutivaMapper;
import com.novacode.gmud.model.DecisaoExecutiva;
import com.novacode.gmud.repository.DecisaoExecutivaRepository;

@Service
@Transactional
public class DecisaoExecutivaServiceImpl implements DecisaoExecutivaService {

    private final DecisaoExecutivaRepository decisaoExecutivaRepository;
    private final DecisaoExecutivaMapper decisaoExecutivaMapper;

    public DecisaoExecutivaServiceImpl(
            DecisaoExecutivaRepository decisaoExecutivaRepository,
            DecisaoExecutivaMapper decisaoExecutivaMapper) {
        this.decisaoExecutivaRepository = decisaoExecutivaRepository;
        this.decisaoExecutivaMapper = decisaoExecutivaMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DecisaoExecutivaResponseDto> findAll(Pageable pageable) {
        return decisaoExecutivaRepository.findAll(pageable)
                .map(decisaoExecutivaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DecisaoExecutivaResponseDto> findAll(
            Pageable pageable,
            UUID unidadeNegocioId,
            UUID projetoId,
            UUID sobreposicaoId,
            UUID riscoId,
            UUID decididoPorId,
            String tipoDecisao,
            Boolean unidadesNotificadas) {
        PredicateSpecification<DecisaoExecutiva> filtros = PredicateSpecification.unrestricted();

        if (unidadeNegocioId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeNegocio").get("id"), unidadeNegocioId));
        }
        if (projetoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projeto").get("id"), projetoId));
        }
        if (sobreposicaoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("sobreposicao").get("id"), sobreposicaoId));
        }
        if (riscoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("risco").get("id"), riscoId));
        }
        if (decididoPorId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("decididoPor").get("id"), decididoPorId));
        }
        if (tipoDecisao != null && !tipoDecisao.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("tipoDecisao"), tipoDecisao.trim().toUpperCase()));
        }
        if (unidadesNotificadas != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadesNotificadas"), unidadesNotificadas));
        }

        return decisaoExecutivaRepository.findBy(filtros, query -> query.page(pageable))
                .map(decisaoExecutivaMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public DecisaoExecutivaResponseDto findById(UUID id) {
        return decisaoExecutivaMapper.toResponse(findEntityById(id));
    }

    @Override
    public DecisaoExecutivaResponseDto create(DecisaoExecutivaRequestDto dto) {
        DecisaoExecutiva entity = decisaoExecutivaMapper.toModel(dto);
        if (entity.getDecididoEm() == null) {
            entity.setDecididoEm(OffsetDateTime.now());
        }
        if (entity.getUnidadesNotificadas() == null) {
            entity.setUnidadesNotificadas(false);
        }
        validateEscopoUnico(entity);
        return decisaoExecutivaMapper.toResponse(decisaoExecutivaRepository.save(entity));
    }

    @Override
    public DecisaoExecutivaResponseDto update(UUID id, DecisaoExecutivaRequestDto dto) {
        DecisaoExecutiva entity = findEntityById(id);
        OffsetDateTime decididoEmAnterior = entity.getDecididoEm();
        decisaoExecutivaMapper.updateModel(dto, entity);
        if (entity.getDecididoEm() == null) {
            entity.setDecididoEm(decididoEmAnterior != null ? decididoEmAnterior : OffsetDateTime.now());
        }
        if (entity.getUnidadesNotificadas() == null) {
            entity.setUnidadesNotificadas(false);
        }
        validateEscopoUnico(entity);
        return decisaoExecutivaMapper.toResponse(decisaoExecutivaRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        decisaoExecutivaRepository.delete(findEntityById(id));
    }

    private DecisaoExecutiva findEntityById(UUID id) {
        return decisaoExecutivaRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("decisaoExecutiva.notfound", id));
    }

    private void validateEscopoUnico(DecisaoExecutiva decisao) {
        long count = Stream.of(
                decisao.getUnidadeNegocio(),
                decisao.getProjeto(),
                decisao.getSobreposicao(),
                decisao.getRisco()
        ).filter(Objects::nonNull).count();

        if (count != 1) {
            throw new RegraDeNegocioException("decisaoExecutiva.escopoExclusivo");
        }
    }
}
