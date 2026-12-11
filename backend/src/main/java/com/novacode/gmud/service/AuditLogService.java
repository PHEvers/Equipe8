package com.novacode.gmud.service;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.novacode.gmud.dto.response.AuditLogResponseDto;

public interface AuditLogService {
    void record(String actor, String method, String path, int responseStatus);

    Page<AuditLogResponseDto> findAll(
            Pageable pageable, String actor, String method, Integer responseStatus, Instant from, Instant to);
}
