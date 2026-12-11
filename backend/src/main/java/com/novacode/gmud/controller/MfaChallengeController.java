package com.novacode.gmud.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.novacode.gmud.dto.request.MfaChallengeRequestDto;
import com.novacode.gmud.dto.response.MfaChallengeResponseDto;
import com.novacode.gmud.service.MfaChallengeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/mfa-challenges")
@Tag(name = "Desafios MFA", description = "Consulta e manutenção de desafios de autenticação multifator")
public class MfaChallengeController {

    private final MfaChallengeService mfaChallengeService;

    public MfaChallengeController(MfaChallengeService mfaChallengeService) {
        this.mfaChallengeService = mfaChallengeService;
    }

    @GetMapping
    @Operation(summary = "Lista desafios MFA com paginação e filtros")
    public ResponseEntity<Page<MfaChallengeResponseDto>> listar(
            @PageableDefault(size = 20, sort = "expiresAt") Pageable pageable,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String challengeType,
            @RequestParam(required = false) Integer maxFailedAttempts) {
        return ResponseEntity.ok(mfaChallengeService.findAll(
                pageable, userId, challengeType, maxFailedAttempts));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca desafio MFA por identificador")
    public ResponseEntity<MfaChallengeResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(mfaChallengeService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo desafio MFA")
    public ResponseEntity<MfaChallengeResponseDto> criar(
            @Valid @RequestBody MfaChallengeRequestDto request) {
        MfaChallengeResponseDto created = mfaChallengeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um desafio MFA existente")
    public ResponseEntity<MfaChallengeResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody MfaChallengeRequestDto request) {
        return ResponseEntity.ok(mfaChallengeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um desafio MFA por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        mfaChallengeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
