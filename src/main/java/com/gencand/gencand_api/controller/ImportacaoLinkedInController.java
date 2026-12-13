package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.response.ImportacaoLinkedInResponse;
import com.gencand.gencand_api.service.ImportacaoLinkedInService;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@RestController
@RequestMapping("/api/importacoes/linkedin")
public class ImportacaoLinkedInController {
    private final ImportacaoLinkedInService service;
    public ImportacaoLinkedInController(ImportacaoLinkedInService service) { this.service = service; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportacaoLinkedInResponse importar(@RequestPart("arquivo") MultipartFile arquivo,
                                                @AuthenticationPrincipal UUID usuarioId) {
        return service.importar(arquivo, usuarioId);
    }
}