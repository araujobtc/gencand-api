package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.AtualizarStatusRequest;
import com.gencand.gencand_api.dto.request.CandidaturaRequest;
import com.gencand.gencand_api.dto.response.CandidaturaResponse;
import com.gencand.gencand_api.dto.response.HistoricoStatusResponse;
import com.gencand.gencand_api.entity.StatusCandidatura;
import com.gencand.gencand_api.service.CandidaturaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController {
    private final CandidaturaService candidaturaService;

    public CandidaturaController(CandidaturaService candidaturaService) {
        this.candidaturaService = candidaturaService;
    }

    @PostMapping
    public ResponseEntity<CandidaturaResponse> criar(@AuthenticationPrincipal UUID usuarioId,
        @Valid @RequestBody CandidaturaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidaturaService.criar(usuarioId, request));
    }

    @GetMapping
    public Page<CandidaturaResponse> listar(
        @AuthenticationPrincipal UUID usuarioId,
        @RequestParam(required = false) StatusCandidatura status,
        @RequestParam(required = false) UUID plataformaId,
        @RequestParam(required = false) Integer ano,
        @RequestParam(required = false) Integer mes,
        @RequestParam(required = false) Integer semestre,
        @PageableDefault(size = 20, sort = "dataCandidatura", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return candidaturaService.listar(usuarioId, status, plataformaId, ano, mes, semestre, pageable);
    }

    @GetMapping("/{id}")
    public CandidaturaResponse buscar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        return candidaturaService.buscar(usuarioId, id);
    }

    @PutMapping("/{id}")
    public CandidaturaResponse atualizar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id,
        @Valid @RequestBody CandidaturaRequest request) {
        return candidaturaService.atualizar(usuarioId, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        candidaturaService.excluir(usuarioId, id);
    }

    @PatchMapping("/{id}/ocultar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ocultar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        candidaturaService.ocultar(usuarioId, id, true);
    }

    @PatchMapping("/{id}/restaurar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restaurar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        candidaturaService.ocultar(usuarioId, id, false);
    }

    @PatchMapping({"/{id}/verifiquei-hoje", "/{id}/verificar"})
    public CandidaturaResponse verificarHoje(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        return candidaturaService.verificarHoje(usuarioId, id);
    }

    @PatchMapping("/{id}/status")
    public CandidaturaResponse atualizarStatus(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id,
        @Valid @RequestBody AtualizarStatusRequest request) {
        return candidaturaService.atualizarStatus(usuarioId, id, request);
    }

    @GetMapping({"/{id}/historico-status", "/{id}/historico"})
    public List<HistoricoStatusResponse> historico(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        return candidaturaService.historico(usuarioId, id);
    }
}
