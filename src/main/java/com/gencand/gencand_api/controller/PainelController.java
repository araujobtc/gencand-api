package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.response.PainelResponse;
import com.gencand.gencand_api.service.PainelService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/painel")
public class PainelController {
    private final PainelService painelService;

    public PainelController(PainelService painelService) {
        this.painelService = painelService;
    }

    @GetMapping
    public PainelResponse consultar(@AuthenticationPrincipal UUID usuarioId) {
        return painelService.consultar(usuarioId);
    }
}
