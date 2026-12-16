package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.AtualizarContatoRequest;
import com.gencand.gencand_api.dto.request.VincularContatoRequest;
import com.gencand.gencand_api.dto.response.ContatoResponse;
import com.gencand.gencand_api.service.ContatoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/candidaturas/{candidaturaId}/contatos")
public class ContatoController {
    private final ContatoService service;

    public ContatoController(ContatoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ContatoResponse> listar(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId) {
        return service.listar(usuarioId, candidaturaId);
    }

    @GetMapping("/sugestoes")
    public List<ContatoResponse> sugerir(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @RequestParam String q) {
        return service.sugerir(usuarioId, candidaturaId, q);
    }

    @PostMapping
    public ResponseEntity<ContatoResponse> vincular(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @Valid @RequestBody VincularContatoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.vincular(usuarioId, candidaturaId, request));
    }

    @PutMapping("/{contatoId}")
    public ContatoResponse atualizar(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @PathVariable UUID contatoId,
        @Valid @RequestBody AtualizarContatoRequest request) {
        return service.atualizar(usuarioId, candidaturaId, contatoId, request);
    }

    @PatchMapping("/{contatoId}/observacao")
    public ContatoResponse atualizarObservacao(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @PathVariable UUID contatoId,
        @RequestBody(required = false) String observacao) {
        return service.atualizarObservacao(usuarioId, candidaturaId, contatoId, observacao);
    }

    @DeleteMapping("/{contatoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desvincular(@AuthenticationPrincipal UUID usuarioId,
        @PathVariable UUID candidaturaId, @PathVariable UUID contatoId) {
        service.desvincular(usuarioId, candidaturaId, contatoId);
    }
}
