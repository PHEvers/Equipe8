package com.novacode.gmud.controller;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.novacode.gmud.dto.response.AuditLogResponseDto;
import com.novacode.gmud.service.AuditLogService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auditoria")
@Tag(name = "Auditoria", description = "Consulta de logs de auditoria do sistema")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    @Operation(summary = "Lista registros de auditoria com paginação e filtros")
    public ResponseEntity<Page<AuditLogResponseDto>> listar(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String method,
            @RequestParam(required = false) Integer responseStatus,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        return ResponseEntity.ok(
                auditLogService.findAll(pageable, actor, method, responseStatus, from, to));
    }
}