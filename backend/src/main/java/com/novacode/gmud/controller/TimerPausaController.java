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

import com.novacode.gmud.dto.request.TimerPausaRequestDto;
import com.novacode.gmud.dto.response.TimerPausaResponseDto;
import com.novacode.gmud.service.TimerPausaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/timer-pausas")
@Tag(name = "Pausas de Timer", description = "Consulta e manutenção de pausas em sessões de timer")
public class TimerPausaController {

    private final TimerPausaService timerPausaService;

    public TimerPausaController(TimerPausaService timerPausaService) {
        this.timerPausaService = timerPausaService;
    }

    @GetMapping
    @Operation(summary = "Lista pausas de timer com paginação e filtros")
    public ResponseEntity<Page<TimerPausaResponseDto>> listar(
            @PageableDefault(size = 20, sort = "inicio") Pageable pageable,
            @RequestParam(required = false) UUID timerSessaoId,
            @RequestParam(required = false) Boolean emAndamento) {
        return ResponseEntity.ok(timerPausaService.findAll(
                pageable, timerSessaoId, emAndamento));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca pausa de timer por identificador")
    public ResponseEntity<TimerPausaResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(timerPausaService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova pausa de timer")
    public ResponseEntity<TimerPausaResponseDto> criar(@Valid @RequestBody TimerPausaRequestDto request) {
        TimerPausaResponseDto created = timerPausaService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma pausa de timer existente")
    public ResponseEntity<TimerPausaResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody TimerPausaRequestDto request) {
        return ResponseEntity.ok(timerPausaService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma pausa de timer por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        timerPausaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}