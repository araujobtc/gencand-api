package com.gencand.gencand_api.controller;

import com.gencand.gencand_api.dto.request.AtualizarConfiguracaoRequest;
import com.gencand.gencand_api.dto.response.ConfiguracaoResponse;
import com.gencand.gencand_api.service.ConfiguracaoService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/configuracoes")
public class ConfiguracaoController {
    private final ConfiguracaoService configuracaoService;

    public ConfiguracaoController(ConfiguracaoService configuracaoService) {
        this.configuracaoService = configuracaoService;
    }

    @GetMapping
    public ConfiguracaoResponse consultar(@AuthenticationPrincipal UUID usuarioId) {
        return configuracaoService.consultar(usuarioId);
    }

    @PutMapping("/nome")
    public java.util.Map<String, String> atualizarNome(@AuthenticationPrincipal UUID usuarioId,
        @Valid @RequestBody com.gencand.gencand_api.dto.request.AtualizarNomeRequest request) {
        return java.util.Map.of("nome", configuracaoService.atualizarNome(usuarioId, request.nome()));
    }

    @PutMapping
    public ConfiguracaoResponse atualizar(@AuthenticationPrincipal UUID usuarioId,
        @Valid @RequestBody AtualizarConfiguracaoRequest request) {
        return configuracaoService.atualizar(usuarioId, request);
    }
}
