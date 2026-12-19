package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.AtualizarStatusRequest;
import com.gencand.gencand_api.dto.request.CandidaturaRequest;
import com.gencand.gencand_api.dto.response.CandidaturaResponse;
import com.gencand.gencand_api.dto.response.HistoricoStatusResponse;
import com.gencand.gencand_api.entity.Candidatura;
import com.gencand.gencand_api.entity.HistoricoStatus;
import com.gencand.gencand_api.entity.Plataforma;
import com.gencand.gencand_api.entity.StatusCandidatura;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.HistoricoStatusRepository;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import com.gencand.gencand_api.util.ValidacaoUrl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class CandidaturaService {
    private final CandidaturaRepository candidaturas;
    private final PlataformaRepository plataformas;
    private final UsuarioRepository usuarios;
    private final HistoricoStatusRepository historicos;

    public CandidaturaService(CandidaturaRepository candidaturas, PlataformaRepository plataformas,
                              UsuarioRepository usuarios, HistoricoStatusRepository historicos) {
        this.candidaturas = candidaturas;
        this.plataformas = plataformas;
        this.usuarios = usuarios;
        this.historicos = historicos;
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
    public Page<CandidaturaResponse> listar(UUID usuarioId, StatusCandidatura status, UUID plataformaId,
        Integer ano, Integer mes, Integer semestre, Pageable pageable) {
        PeriodoCandidatura periodo = PeriodoCandidatura.calcular(ano, mes, semestre);
        Specification<Candidatura> filtro = (root, query, cb) -> cb.and(
            cb.equal(root.get("usuario").get("id"), usuarioId),
            cb.isFalse(root.get("oculta"))
        );
        if (status != null) filtro = filtro.and((root, query, cb) -> cb.equal(root.get("status"), status));
        if (plataformaId != null) filtro = filtro.and((root, query, cb) ->
            cb.equal(root.get("plataforma").get("id"), plataformaId));
        if (periodo != null) filtro = filtro.and((root, query, cb) -> cb.and(
            cb.greaterThanOrEqualTo(root.<LocalDate>get("dataCandidatura"), periodo.inicio()),
            cb.lessThan(root.<LocalDate>get("dataCandidatura"), periodo.fimExclusivo())
        ));
        return candidaturas.findAll(filtro, pageable).map(CandidaturaResponse::de);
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
        candidaturas.delete(obterAtiva(usuarioId, candidaturaId));
    }

    @Transactional
    public void ocultar(UUID usuarioId, UUID candidaturaId, boolean oculta) {
        Candidatura candidatura = candidaturas.findByIdAndUsuarioId(candidaturaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada."));
        candidatura.setOculta(oculta);
        candidaturas.save(candidatura);
    }

    @Transactional
    public CandidaturaResponse verificarHoje(UUID usuarioId, UUID candidaturaId) {
        Candidatura candidatura = obterAtiva(usuarioId, candidaturaId);
        candidatura.setDataAtualizacao(Instant.now());
        return CandidaturaResponse.de(candidaturas.save(candidatura));
    }

    @Transactional
    public CandidaturaResponse atualizarStatus(UUID usuarioId, UUID candidaturaId, AtualizarStatusRequest request) {
        Candidatura candidatura = obterAtiva(usuarioId, candidaturaId);
        var novoStatus = request.status();
        if (novoStatus != candidatura.getStatus()) {
            Instant agora = Instant.now();
            String anterior = candidatura.getStatus() == null ? null : candidatura.getStatus().name();
            candidatura.setStatus(novoStatus);
            candidatura.setDataAtualizacao(agora);
            candidaturas.save(candidatura);
            historicos.save(new HistoricoStatus(candidatura, anterior, novoStatus.name(), agora));
        }
        return CandidaturaResponse.de(candidatura);
    }

    @Transactional(readOnly = true)
    public List<HistoricoStatusResponse> historico(UUID usuarioId, UUID candidaturaId) {
        Candidatura candidatura = obterAtiva(usuarioId, candidaturaId);
        return historicos.findByCandidaturaIdOrderByAlteradoEmDesc(candidatura.getId())
            .stream().map(HistoricoStatusResponse::de).toList();
    }

    private Candidatura obterAtiva(UUID usuarioId, UUID candidaturaId) {
        return candidaturas.findByIdAndUsuarioIdAndOcultaFalse(candidaturaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada."));
    }

    private void aplicarDados(Candidatura candidatura, UUID usuarioId, CandidaturaRequest request) {
        candidatura.setTitulo(request.titulo().trim());
        candidatura.setEmpresa(request.empresa().trim());
        candidatura.setLink(ValidacaoUrl.validarLink(request.link()));
        candidatura.setObservacao(normalizar(request.observacao()));
        candidatura.setDataCandidatura(request.dataCandidatura() == null
            ? LocalDate.now(ZoneId.of("America/Sao_Paulo")) : request.dataCandidatura());

        if (request.plataformaId() != null) {
            Plataforma plataforma = plataformas.findById(request.plataformaId())
                .filter(p -> p.getUsuario().getId().equals(usuarioId) && !p.isOculta())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A plataforma informada não existe ou não pertence à usuária."));
            candidatura.setPlataforma(plataforma);
            return;
        }
        candidatura.setPlataforma(reconhecerPlataforma(candidatura, usuarioId));
    }

    private Plataforma reconhecerPlataforma(Candidatura candidatura, UUID usuarioId) {
        String dominio = DominioPlataforma.extrair(candidatura.getLink());
        if (dominio == null) return null;
        // Normaliza também os domínios já existentes, pois versões anteriores armazenavam
        // URLs completas (ex.: https://www.linkedin.com/) no campo dominio.
        var existente = plataformas.findByUsuarioId(usuarioId).stream()
            .filter(plataforma -> dominio.equals(DominioPlataforma.canonico(plataforma.getDominio())))
            .findFirst();
        if (existente.isPresent()) {
            Plataforma plataforma = existente.get();
            return plataforma.isOculta() ? null : plataforma;
        }
        Plataforma nova = new Plataforma();
        nova.setUsuario(candidatura.getUsuario());
        nova.setDominio(dominio);
        nova.setNome(DominioPlataforma.nome(dominio));
        nova.setLink("https://" + dominio);
        return plataformas.save(nova);
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
