package com.novacode.gmud.service;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.novacode.gmud.dto.response.AuditLogResponseDto;
import com.novacode.gmud.model.AuditLog;
import com.novacode.gmud.repository.AuditLogRepository;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogServiceImpl(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String actor, String method, String path, int responseStatus) {
        AuditLog log = new AuditLog();
        log.setActorUsername(actor);
        String action = method + " " + path;
        log.setAction(action.length() <= 100 ? action : action.substring(0, 100));
        log.setHttpMethod(method);
        log.setRequestPath(path);
        log.setResponseStatus(responseStatus);
        repository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLogResponseDto> findAll(
            Pageable pageable, String actor, String method, Integer responseStatus, Instant from, Instant to) {
        PredicateSpecification<AuditLog> filtros = PredicateSpecification.unrestricted();
        if (actor != null && !actor.isBlank()) {
            String filtro = "%" + actor.trim().toLowerCase() + "%";
            filtros = filtros.and((root, builder) ->
                    builder.like(builder.lower(root.get("actorUsername")), filtro));
        }
        if (method != null && !method.isBlank()) {
            filtros = filtros.and((root, builder) ->
                    builder.equal(builder.upper(root.get("httpMethod")), method.trim().toUpperCase()));
        }
        if (responseStatus != null) {
            filtros = filtros.and((root, builder) ->
                    builder.equal(root.get("responseStatus"), responseStatus));
        }
        if (from != null) {
            filtros = filtros.and((root, builder) ->
                    builder.greaterThanOrEqualTo(root.get("createdAt"), from));
        }
        if (to != null) {
            filtros = filtros.and((root, builder) ->
                    builder.lessThanOrEqualTo(root.get("createdAt"), to));
        }
        return repository.findBy(filtros, query -> query.page(pageable))
                .map(log -> new AuditLogResponseDto(
                        log.getId(),
                        log.getActorUsername(),
                        log.getHttpMethod(),
                        log.getRequestPath(),
                        log.getResponseStatus(),
                        log.getCreatedAt()));
    }
}
