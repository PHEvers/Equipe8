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

import com.novacode.gmud.dto.request.TimesheetRequestDto;
import com.novacode.gmud.dto.response.TimesheetResponseDto;
import com.novacode.gmud.service.TimesheetService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/timesheets")
@Tag(name = "Timesheets", description = "Consulta e manutenção de folhas de horas (timesheets)")
public class TimesheetController {

    private final TimesheetService timesheetService;

    public TimesheetController(TimesheetService timesheetService) {
        this.timesheetService = timesheetService;
    }

    @GetMapping
    @Operation(summary = "Lista timesheets com paginação e filtros")
    public ResponseEntity<Page<TimesheetResponseDto>> listar(
            @PageableDefault(size = 20, sort = "periodoInicio") Pageable pageable,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID aprovadoPorId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDate periodoInicioApos,
            @RequestParam(required = false) LocalDate periodoFimAte) {
        return ResponseEntity.ok(timesheetService.findAll(
                pageable, userId, aprovadoPorId, status, periodoInicioApos, periodoFimAte));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca timesheet por identificador")
    public ResponseEntity<TimesheetResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(timesheetService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria um novo timesheet")
    public ResponseEntity<TimesheetResponseDto> criar(@Valid @RequestBody TimesheetRequestDto request) {
        TimesheetResponseDto created = timesheetService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um timesheet existente")
    public ResponseEntity<TimesheetResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody TimesheetRequestDto request) {
        return ResponseEntity.ok(timesheetService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove um timesheet por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        timesheetService.delete(id);
        return ResponseEntity.noContent().build();
    }
}