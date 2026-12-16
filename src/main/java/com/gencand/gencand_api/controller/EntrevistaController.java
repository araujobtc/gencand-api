package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.EntrevistaRequest;
import com.gencand.gencand_api.dto.request.LembreteEntrevistaRequest;
import com.gencand.gencand_api.dto.response.EntrevistaResponse;
import com.gencand.gencand_api.dto.response.LembreteEntrevistaResponse;
import com.gencand.gencand_api.service.EntrevistaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/candidaturas/{candidaturaId}/entrevistas")
public class EntrevistaController {
    private final EntrevistaService service;

    public EntrevistaController(EntrevistaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EntrevistaResponse> criar(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @Valid @RequestBody EntrevistaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(usuarioId, candidaturaId, request));
    }

    @GetMapping
    public List<EntrevistaResponse> listar(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId) {
        return service.listar(usuarioId, candidaturaId);
    }

    @PutMapping("/{entrevistaId}")
    public EntrevistaResponse atualizar(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @PathVariable UUID entrevistaId,
        @Valid @RequestBody EntrevistaRequest request) {
        return service.atualizar(usuarioId, candidaturaId, entrevistaId, request);
    }

    @DeleteMapping("/{entrevistaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @PathVariable UUID entrevistaId) {
        service.excluir(usuarioId, candidaturaId, entrevistaId);
    }

    @PostMapping("/{entrevistaId}/lembretes")
    public ResponseEntity<LembreteEntrevistaResponse> adicionarLembrete(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @PathVariable UUID entrevistaId,
        @Valid @RequestBody LembreteEntrevistaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.adicionarLembrete(usuarioId,
            candidaturaId, entrevistaId, request.minutosAntes()));
    }

    @DeleteMapping("/{entrevistaId}/lembretes/{lembreteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerLembretePorId(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID candidaturaId,
        @PathVariable UUID entrevistaId, @PathVariable UUID lembreteId) {
        service.removerLembrete(usuarioId, candidaturaId, entrevistaId, lembreteId);
    }

    // Alias do contrato anterior: identifica o lembrete pelo intervalo, não pelo UUID.
    @DeleteMapping("/{entrevistaId}/lembretes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerLembretePorIntervalo(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @PathVariable UUID entrevistaId,
        @RequestParam int minutosAntes) {
        service.removerLembrete(usuarioId, candidaturaId, entrevistaId, minutosAntes);
    }
}
