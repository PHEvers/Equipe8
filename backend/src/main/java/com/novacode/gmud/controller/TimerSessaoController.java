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

import com.novacode.gmud.dto.request.TimerSessaoRequestDto;
import com.novacode.gmud.dto.response.TimerSessaoResponseDto;
import com.novacode.gmud.service.TimerSessaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/timer-sessoes")
@Tag(name = "Sessões de Timer", description = "Consulta e manutenção de sessões de cronômetro/timer")
public class TimerSessaoController {

    private final TimerSessaoService timerSessaoService;

    public TimerSessaoController(TimerSessaoService timerSessaoService) {
        this.timerSessaoService = timerSessaoService;
    }

    @GetMapping
    @Operation(summary = "Lista sessões de timer com paginação e filtros")
    public ResponseEntity<Page<TimerSessaoResponseDto>> listar(
            @PageableDefault(size = 20, sort = "criadoEm") Pageable pageable,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID tarefaId,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(timerSessaoService.findAll(
                pageable, userId, tarefaId, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca sessão de timer por identificador")
    public ResponseEntity<TimerSessaoResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(timerSessaoService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova sessão de timer")
    public ResponseEntity<TimerSessaoResponseDto> criar(@Valid @RequestBody TimerSessaoRequestDto request) {
        TimerSessaoResponseDto created = timerSessaoService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma sessão de timer existente")
    public ResponseEntity<TimerSessaoResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody TimerSessaoRequestDto request) {
        return ResponseEntity.ok(timerSessaoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma sessão de timer por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        timerSessaoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}