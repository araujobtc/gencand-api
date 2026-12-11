package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.PlataformaRequest;
import com.gencand.gencand_api.dto.response.PlataformaResponse;
import com.gencand.gencand_api.service.PlataformaService;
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
    public ResponseEntity<PlataformaResponse> criar(
        @AuthenticationPrincipal UUID usuarioId,
        @Valid @RequestBody PlataformaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(plataformaService.criar(usuarioId, request));
    }

    @GetMapping
    public List<PlataformaResponse> listar(@AuthenticationPrincipal UUID usuarioId) {
        return plataformaService.listar(usuarioId);
    }
}
