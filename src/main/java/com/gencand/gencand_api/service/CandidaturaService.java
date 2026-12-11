package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.CandidaturaRequest;
import com.gencand.gencand_api.dto.response.CandidaturaResponse;
import com.gencand.gencand_api.entity.Candidatura;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class CandidaturaService {
    private final CandidaturaRepository candidaturas;
    private final PlataformaRepository plataformas;
    private final UsuarioRepository usuarios;

    public CandidaturaService(CandidaturaRepository candidaturas, PlataformaRepository plataformas,
                              UsuarioRepository usuarios) {
        this.candidaturas = candidaturas;
        this.plataformas = plataformas;
        this.usuarios = usuarios;
    }

    @Transactional
    public CandidaturaResponse criar(UUID usuarioId, CandidaturaRequest request) {
        var usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Candidatura candidatura = new Candidatura();
        candidatura.setUsuario(usuario);
        aplicarDados(candidatura, usuarioId, request);
        candidatura.setDataAtualizacao(Instant.now());
        return CandidaturaResponse.de(candidaturas.save(candidatura));
    }

    @Transactional(readOnly = true)
    public Page<CandidaturaResponse> listar(UUID usuarioId, Pageable pageable) {
        return candidaturas.findByUsuarioIdAndOculta(usuarioId, false, pageable)
            .map(CandidaturaResponse::de);
    }

    @Transactional(readOnly = true)
    public CandidaturaResponse buscar(UUID usuarioId, UUID candidaturaId) {
        return CandidaturaResponse.de(obterAtiva(usuarioId, candidaturaId));
    }

    @Transactional
    public CandidaturaResponse atualizar(UUID usuarioId, UUID candidaturaId, CandidaturaRequest request) {
        Candidatura candidatura = obterAtiva(usuarioId, candidaturaId);
        aplicarDados(candidatura, usuarioId, request);
        candidatura.setDataAtualizacao(Instant.now());
        return CandidaturaResponse.de(candidaturas.save(candidatura));
    }

    @Transactional
    public void excluir(UUID usuarioId, UUID candidaturaId) {
        Candidatura candidatura = obterAtiva(usuarioId, candidaturaId);
        candidaturas.delete(candidatura);
    }

    @Transactional
    public void ocultar(UUID usuarioId, UUID candidaturaId, boolean oculta) {
        Candidatura candidatura = candidaturas.findByIdAndUsuarioId(usuarioId == null ? null : candidaturaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada."));
        candidatura.setOculta(oculta);
        candidaturas.save(candidatura);
    }

    private Candidatura obterAtiva(UUID usuarioId, UUID candidaturaId) {
        return candidaturas.findByIdAndUsuarioIdAndOcultaFalse(candidaturaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada."));
    }

    private void aplicarDados(Candidatura candidatura, UUID usuarioId, CandidaturaRequest request) {
        candidatura.setTitulo(request.titulo().trim());
        candidatura.setEmpresa(request.empresa().trim());
        candidatura.setLink(normalizar(request.link()));
        candidatura.setObservacao(normalizar(request.observacao()));
        candidatura.setDataCandidatura(request.dataCandidatura() == null
            ? LocalDate.now(ZoneId.of("America/Sao_Paulo")) : request.dataCandidatura());
        if (request.plataformaId() == null) {
            candidatura.setPlataforma(null);
        } else {
            var plataforma = plataformas.findById(request.plataformaId())
                .filter(p -> p.getUsuario().getId().equals(usuarioId) && !p.isOculta())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A plataforma informada não existe ou não pertence à usuária."));
            candidatura.setPlataforma(plataforma);
        }
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
