package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.AtualizarConfiguracaoRequest;
import com.gencand.gencand_api.dto.response.ConfiguracaoResponse;
import com.gencand.gencand_api.entity.FrequenciaAlerta;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.UUID;

@Service
public class ConfiguracaoService {
    private static final Set<String> DIAS = Set.of(
        "SEGUNDA", "TERCA", "QUARTA", "QUINTA", "SEXTA", "SABADO", "DOMINGO"
    );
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
    public String atualizarNome(UUID usuarioId, String nome) {
        var usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        String nomeNormalizado = nome == null ? "" : nome.trim().replaceAll("\\s+", " ");
        if (nomeNormalizado.length() < 2 || nomeNormalizado.length() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome deve ter entre 2 e 10 caracteres.");
        }
        usuario.setNome(nomeNormalizado);
        return usuarios.save(usuario).getNome();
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
        if (request.diasParaParada() != null) usuario.setDiasParaParada(request.diasParaParada());
        if (request.frequenciaEmail() != null) usuario.setFreqEmail(request.frequenciaEmail().name());
        if (request.frequenciaCelular() != null) usuario.setFreqCelular(request.frequenciaCelular().name());
        if (request.diaSemanaResumo() != null) {
            String dia = request.diaSemanaResumo().trim().toUpperCase();
            if (!DIAS.contains(dia)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dia da semana inválido.");
            }
            usuario.setDiaSemanaResumo(dia);
        }
        return ConfiguracaoResponse.de(usuarios.save(usuario));
    }
}
