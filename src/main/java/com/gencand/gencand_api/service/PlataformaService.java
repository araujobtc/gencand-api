package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.PlataformaRequest;
import com.gencand.gencand_api.dto.response.PlataformaResponse;
import com.gencand.gencand_api.entity.Plataforma;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import com.gencand.gencand_api.util.ValidacaoUrl;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class PlataformaService {
    private final PlataformaRepository plataformas;
    private final CandidaturaRepository candidaturas;
    private final UsuarioRepository usuarios;

    public PlataformaService(PlataformaRepository plataformas, CandidaturaRepository candidaturas,
                             UsuarioRepository usuarios) {
        this.plataformas = plataformas;
        this.candidaturas = candidaturas;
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
        aplicar(plataforma, request);
        return PlataformaResponse.de(plataformas.save(plataforma));
    }

    @Transactional(readOnly = true)
    public List<PlataformaResponse> listar(UUID usuarioId, boolean incluirOcultas) {
        var resultado = incluirOcultas
            ? plataformas.findByUsuarioIdOrderByNomeAsc(usuarioId)
            : plataformas.findByUsuarioIdAndOcultaFalseOrderByNomeAsc(usuarioId);
        return resultado.stream().map(PlataformaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public PlataformaResponse buscar(UUID usuarioId, UUID plataformaId) {
        return PlataformaResponse.de(obter(usuarioId, plataformaId));
    }

    @Transactional
    public PlataformaResponse atualizar(UUID usuarioId, UUID plataformaId, PlataformaRequest request) {
        Plataforma plataforma = obter(usuarioId, plataformaId);
        String nome = request.nome().trim();
        if (!plataforma.getNome().equalsIgnoreCase(nome)
            && plataformas.existsByUsuarioIdAndNomeIgnoreCase(usuarioId, nome)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma plataforma com esse nome.");
        }
        aplicar(plataforma, request);
        return PlataformaResponse.de(plataformas.save(plataforma));
    }

    @Transactional
    public void ocultar(UUID usuarioId, UUID plataformaId, boolean oculta) {
        Plataforma plataforma = obter(usuarioId, plataformaId);
        plataforma.setOculta(oculta);
        plataformas.save(plataforma);
    }

    @Transactional
    public void excluir(UUID usuarioId, UUID plataformaId, EstrategiaExclusaoPlataforma estrategia) {
        Plataforma plataforma = obter(usuarioId, plataformaId);
        var vinculadas = candidaturas.findByPlataformaIdAndUsuarioId(plataformaId, usuarioId);
        switch (estrategia) {
            case EXCLUIR_CANDIDATURAS -> candidaturas.deleteAll(vinculadas);
            case OCULTAR_CANDIDATURAS -> {
                vinculadas.forEach(c -> c.setOculta(true));
                candidaturas.saveAll(vinculadas);
            }
            case MANTER_CANDIDATURAS -> { /* A FK remove apenas o vínculo com a plataforma. */ }
        }
        plataformas.delete(plataforma);
    }

    private Plataforma obter(UUID usuarioId, UUID plataformaId) {
        return plataformas.findByIdAndUsuarioId(plataformaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plataforma não encontrada."));
    }

    private void aplicar(Plataforma plataforma, PlataformaRequest request) {
        plataforma.setNome(request.nome().trim());
        String dominioValidado = ValidacaoUrl.validarDominio(request.dominio());
        plataforma.setDominio(DominioPlataforma.extrair(dominioValidado));
        plataforma.setLink(ValidacaoUrl.validarLink(request.link()));
        plataforma.setObservacao(normalizar(request.observacao()));
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    public enum EstrategiaExclusaoPlataforma {
        MANTER_CANDIDATURAS, OCULTAR_CANDIDATURAS, EXCLUIR_CANDIDATURAS
    }
}
