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

import com.novacode.gmud.dto.request.AlocacaoProfissionalRequestDto;
import com.novacode.gmud.dto.response.AlocacaoProfissionalResponseDto;
import com.novacode.gmud.service.AlocacaoProfissionalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/alocacoes-profissionais")
@Tag(name = "Alocações de Profissionais", description = "Consulta e manutenção de alocações de profissionais")
public class AlocacaoProfissionalController {

    private final AlocacaoProfissionalService alocacaoProfissionalService;

    public AlocacaoProfissionalController(AlocacaoProfissionalService alocacaoProfissionalService) {
        this.alocacaoProfissionalService = alocacaoProfissionalService;
    }

    @GetMapping
    @Operation(summary = "Lista alocações de profissionais com paginação e filtros")
    public ResponseEntity<Page<AlocacaoProfissionalResponseDto>> listar(
            @PageableDefault(size = 20, sort = "dataInicio") Pageable pageable,
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) UUID contratoId,
            @RequestParam(required = false) UUID projetoId,
            @RequestParam(required = false) LocalDate dataInicioApos,
            @RequestParam(required = false) Boolean faturavel,
            @RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(alocacaoProfissionalService.findAll(
                pageable, userId, contratoId, projetoId, dataInicioApos, faturavel, ativo));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca alocação de profissional por identificador")
    public ResponseEntity<AlocacaoProfissionalResponseDto> buscarPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(alocacaoProfissionalService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Cria uma nova alocação de profissional")
    public ResponseEntity<AlocacaoProfissionalResponseDto> criar(
            @Valid @RequestBody AlocacaoProfissionalRequestDto request) {
        AlocacaoProfissionalResponseDto created = alocacaoProfissionalService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma alocação de profissional existente")
    public ResponseEntity<AlocacaoProfissionalResponseDto> atualizar(
            @PathVariable UUID id, @Valid @RequestBody AlocacaoProfissionalRequestDto request) {
        return ResponseEntity.ok(alocacaoProfissionalService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma alocação de profissional por identificador")
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        alocacaoProfissionalService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
