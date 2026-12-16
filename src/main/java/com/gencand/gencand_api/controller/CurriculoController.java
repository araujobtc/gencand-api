package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.response.CurriculoResponse;
import com.gencand.gencand_api.entity.Curriculo;
import com.gencand.gencand_api.service.CurriculoService;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {
    private final CurriculoService service;

    public CurriculoController(CurriculoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CurriculoResponse> listar(@AuthenticationPrincipal UUID usuarioId) {
        return service.listar(usuarioId);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CurriculoResponse> enviar(@AuthenticationPrincipal UUID usuarioId,
        @RequestPart("nome") String nome, @RequestPart("arquivo") MultipartFile arquivo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.enviar(usuarioId, nome, arquivo));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> baixar(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        Curriculo curriculo = service.baixar(usuarioId, id);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment().filename("curriculo-" + curriculo.getId() + ".pdf").build().toString())
            .body(curriculo.getArquivo());
    }

    @PutMapping("/{id}/principal")
    public CurriculoResponse principalPut(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        return service.principal(usuarioId, id);
    }

    // Compatibilidade com o contrato anterior: PATCH retorna 204 sem corpo.
    @PatchMapping("/{id}/principal")
    public ResponseEntity<Void> principalPatch(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        service.principal(usuarioId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@AuthenticationPrincipal UUID usuarioId, @PathVariable UUID id) {
        service.excluir(usuarioId, id);
        return ResponseEntity.noContent().build();
    }
}
