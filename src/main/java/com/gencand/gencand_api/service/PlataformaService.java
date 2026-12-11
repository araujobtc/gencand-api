package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.PlataformaRequest;
import com.gencand.gencand_api.dto.response.PlataformaResponse;
import com.gencand.gencand_api.entity.Plataforma;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PlataformaService {
    private final PlataformaRepository plataformas;
    private final UsuarioRepository usuarios;

    public PlataformaService(PlataformaRepository plataformas, UsuarioRepository usuarios) {
        this.plataformas = plataformas;
        this.usuarios = usuarios;
    }

    @Transactional
    public PlataformaResponse criar(UUID usuarioId, PlataformaRequest request) {
        String nome = request.nome().trim();
        if (plataformas.existsByUsuarioIdAndNomeIgnoreCase(usuarioId, nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma plataforma com esse nome.");
        }
        var usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Plataforma plataforma = new Plataforma();
        plataforma.setUsuario(usuario);
        plataforma.setNome(nome);
        plataforma.setLink(normalizar(request.link()));
        plataforma.setObservacao(normalizar(request.observacao()));
        return PlataformaResponse.de(plataformas.save(plataforma));
    }

    @Transactional(readOnly = true)
    public List<PlataformaResponse> listar(UUID usuarioId) {
        return plataformas.findByUsuarioIdAndOcultaFalseOrderByNomeAsc(usuarioId)
            .stream().map(PlataformaResponse::de).toList();
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
