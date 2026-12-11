package com.novacode.gmud.controller;

import java.net.URI;
import java.time.LocalDate;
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

import com.novacode.gmud.dto.request.TimesheetItemRequestDto;
import com.novacode.gmud.dto.response.TimesheetItemResponseDto;
import com.novacode.gmud.service.TimesheetItemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/timesheet-itens")
@Tag(name = "Itens de Timesheet", description = "Consulta e manutenção de lançamentos de horas em timesheets")
public class TimesheetItemController {

    private final TimesheetItemService timesheetItemService;

    public TimesheetItemController(TimesheetItemService timesheetItemService) {
        this.timesheetItemService = timesheetItemService;
    }

    @GetMapping
    @Operation(summary = "Lista itens de timesheet com paginação e filtros")
    public ResponseEntity<Page<TimesheetItemResponseDto>> listar(
            @PageableDefault(size = 20, sort = "dataTrabalho") Pageable pageable,
            @RequestParam(required = false) UUID timesheetId,
            @RequestParam(required = false) UUID tarefaId,
            @RequestParam(required = false) UUID projetoId,
            @RequestParam(required = false) UUID contratoId,
            @RequestParam(required = false) UUID unidadeNegocioId,
            @RequestParam(required = false) LocalDate dataTrabalho,
            @RequestParam(required = false) String atividade,
            @RequestParam(required = false) String tipoJornada,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean faturavel,
            @RequestParam(required = false) Boolean pago,
            @RequestParam(required = false) Boolean aprovado) {
        return ResponseEntity.ok(timesheetItemService.findAll(
                pageable, timesheetId, tarefaId, projetoId, contratoId, unidadeNegocioId,
                dataTrabalho, atividade, tipoJornada, status, faturavel, pago, aprovado));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca item de timesheet por identificador")
    public ResponseEntity<TimesheetItemResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(timesheetItemService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo item de timesheet")
    public ResponseEntity<TimesheetItemResponseDto> criar(
            @Valid @RequestBody TimesheetItemRequestDto request) {
        TimesheetItemResponseDto created = timesheetItemService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um item de timesheet existente")
    public ResponseEntity<TimesheetItemResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody TimesheetItemRequestDto request) {
        return ResponseEntity.ok(timesheetItemService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um item de timesheet por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        timesheetItemService.delete(id);
        return ResponseEntity.noContent().build();
    }
}