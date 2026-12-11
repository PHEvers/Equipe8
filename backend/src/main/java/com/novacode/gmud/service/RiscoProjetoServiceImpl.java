package com.novacode.gmud.service;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.request.RiscoProjetoRequestDto;
import com.novacode.gmud.dto.response.RiscoProjetoResponseDto;
import com.novacode.gmud.exception.RegistroNaoEncontradoException;
import com.novacode.gmud.exception.RegraDeNegocioException;
import com.novacode.gmud.mapper.RiscoProjetoMapper;
import com.novacode.gmud.model.RiscoProjeto;
import com.novacode.gmud.repository.RiscoProjetoRepository;

@Service
@Transactional
public class RiscoProjetoServiceImpl implements RiscoProjetoService {

    private final RiscoProjetoRepository riscoProjetoRepository;
    private final RiscoProjetoMapper riscoProjetoMapper;

    public RiscoProjetoServiceImpl(
            RiscoProjetoRepository riscoProjetoRepository,
            RiscoProjetoMapper riscoProjetoMapper) {
        this.riscoProjetoRepository = riscoProjetoRepository;
        this.riscoProjetoMapper = riscoProjetoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RiscoProjetoResponseDto> findAll(Pageable pageable) {
        return riscoProjetoRepository.findAll(pageable).map(riscoProjetoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RiscoProjetoResponseDto> findAll(
            Pageable pageable,
            UUID projetoId,
            String titulo,
            String causaRaiz,
            String severidade,
            String status) {
        PredicateSpecification<RiscoProjeto> filtros = PredicateSpecification.unrestricted();

        if (projetoId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("projeto").get("id"), projetoId));
        }
        if (titulo != null && !titulo.isBlank()) {
            String filtro = "%" + titulo.trim().toLowerCase() + "%";
            filtros = filtros.and((from, builder) ->
                    builder.like(builder.lower(from.get("titulo")), filtro));
        }
        if (causaRaiz != null && !causaRaiz.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("causaRaiz"), causaRaiz.trim().toUpperCase()));
        }
        if (severidade != null && !severidade.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("severidade"), severidade.trim().toUpperCase()));
        }
        if (status != null && !status.isBlank()) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("status"), status.trim().toUpperCase()));
        }

        return riscoProjetoRepository.findBy(filtros, query -> query.page(pageable))
                .map(riscoProjetoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public RiscoProjetoResponseDto findById(UUID id) {
        return riscoProjetoMapper.toResponse(findEntityById(id));
    }

    @Override
    public RiscoProjetoResponseDto create(RiscoProjetoRequestDto dto) {
        RiscoProjeto entity = riscoProjetoMapper.toModel(dto);
        if (entity.getIdentificadoEm() == null) {
            entity.setIdentificadoEm(OffsetDateTime.now());
        }
        validateResolucao(entity);
        return riscoProjetoMapper.toResponse(riscoProjetoRepository.save(entity));
    }

    @Override
    public RiscoProjetoResponseDto update(UUID id, RiscoProjetoRequestDto dto) {
        RiscoProjeto entity = findEntityById(id);
        OffsetDateTime identificadoAnterior = entity.getIdentificadoEm();
        riscoProjetoMapper.updateModel(dto, entity);
        if (entity.getIdentificadoEm() == null) {
            entity.setIdentificadoEm(identificadoAnterior != null ? identificadoAnterior : OffsetDateTime.now());
        }
        validateResolucao(entity);
        return riscoProjetoMapper.toResponse(riscoProjetoRepository.save(entity));
    }

    @Override
    public void delete(UUID id) {
        riscoProjetoRepository.delete(findEntityById(id));
    }

    private RiscoProjeto findEntityById(UUID id) {
        return riscoProjetoRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("riscoProjeto.notfound", id));
    }

    private void validateResolucao(RiscoProjeto risco) {
        String statusName = risco.getStatus() != null ? risco.getStatus().name() : "";
        boolean resolvido = "RESOLVIDO".equals(statusName);
        if (resolvido && risco.getResolvidoEm() == null) {
            throw new RegraDeNegocioException("riscoProjeto.resolvidoEmObrigatorio");
        }
        if (!resolvido && risco.getResolvidoEm() != null) {
            throw new RegraDeNegocioException("riscoProjeto.resolvidoEmNaoPermitido");
        }
    }
}
