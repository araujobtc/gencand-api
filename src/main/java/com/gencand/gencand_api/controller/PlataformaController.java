package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.PlataformaRequest;
import com.gencand.gencand_api.dto.response.PlataformaResponse;
import com.gencand.gencand_api.service.PlataformaService;
import com.gencand.gencand_api.service.PlataformaService.EstrategiaExclusaoPlataforma;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/plataformas")
public class PlataformaController {
    private final PlataformaService plataformaService;

    public PlataformaController(PlataformaService plataformaService) {
        this.plataformaService = plataformaService;
    }

    @PostMapping
    public ResponseEntity<PlataformaResponse> criar(@AuthenticationPrincipal UUID usuarioId,
        @Valid @RequestBody PlataformaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(plataformaService.criar(usuarioId, request));
    }

    @GetMapping
    public List<PlataformaResponse> listar(@AuthenticationPrincipal UUID usuarioId,
        @RequestParam(defaultValue = "false") boolean incluirOcultas) {
        return plataformaService.listar(usuarioId, incluirOcultas);
    }

    @GetMapping("/{id}")
    public PlataformaResponse buscar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        return plataformaService.buscar(usuarioId, id);
    }

    @PutMapping("/{id}")
    public PlataformaResponse atualizar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id,
        @Valid @RequestBody PlataformaRequest request) {
        return plataformaService.atualizar(usuarioId, id, request);
    }

    @PatchMapping("/{id}/ocultar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ocultar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        plataformaService.ocultar(usuarioId, id, true);
    }

    @PatchMapping("/{id}/restaurar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restaurar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        plataformaService.ocultar(usuarioId, id, false);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id,
        @RequestParam(defaultValue = "MANTER_CANDIDATURAS") EstrategiaExclusaoPlataforma estrategia) {
        plataformaService.excluir(usuarioId, id, estrategia);
    }
}
