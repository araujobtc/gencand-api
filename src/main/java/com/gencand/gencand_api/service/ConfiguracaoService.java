package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.AtualizarConfiguracaoRequest;
import com.gencand.gencand_api.dto.response.ConfiguracaoResponse;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class ConfiguracaoService {
    private final UsuarioRepository usuarios;

    public ConfiguracaoService(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public ConfiguracaoResponse consultar(UUID usuarioId) {
        var usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return ConfiguracaoResponse.de(usuario);
    }

    @Transactional
    public ConfiguracaoResponse atualizar(UUID usuarioId, AtualizarConfiguracaoRequest request) {
        var usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        usuario.setPeriodoPadrao(request.periodoPadrao().name());
        if (request.lembretesEntrevistaMinutos() != null) {
            if (request.lembretesEntrevistaMinutos().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe ao menos um lembrete padrão ou remova a preferência pela tela de configurações.");
            }
            usuario.setLembretesEntrevistaPadrao(request.lembretesEntrevistaMinutos());
        }
        return ConfiguracaoResponse.de(usuarios.save(usuario));
    }
}
