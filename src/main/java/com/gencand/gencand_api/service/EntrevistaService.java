package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.EntrevistaRequest;
import com.gencand.gencand_api.dto.response.EntrevistaResponse;
import com.gencand.gencand_api.dto.response.LembreteEntrevistaResponse;
import com.gencand.gencand_api.entity.Entrevista;
import com.gencand.gencand_api.entity.HistoricoStatus;
import com.gencand.gencand_api.entity.LembreteEntrevista;
import com.gencand.gencand_api.entity.StatusCandidatura;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.EntrevistaRepository;
import com.gencand.gencand_api.repository.HistoricoStatusRepository;
import com.gencand.gencand_api.repository.LembreteEntrevistaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class EntrevistaService {
    private static final Set<String> TIPOS = Set.of("RH", "TECNICA", "GESTOR", "GRUPO", "FINAL", "OUTRA");
    private static final Set<String> PLATAFORMAS = Set.of("TEAMS", "MEET", "ZOOM", "TELEFONE", "OUTRA");

    private final CandidaturaRepository candidaturas;
    private final EntrevistaRepository entrevistas;
    private final LembreteEntrevistaRepository lembretes;
    private final UsuarioRepository usuarios;
    private final HistoricoStatusRepository historicos;

    public EntrevistaService(CandidaturaRepository candidaturas, EntrevistaRepository entrevistas,
        LembreteEntrevistaRepository lembretes, UsuarioRepository usuarios,
        HistoricoStatusRepository historicos) {
        this.candidaturas = candidaturas;
        this.entrevistas = entrevistas;
        this.lembretes = lembretes;
        this.usuarios = usuarios;
        this.historicos = historicos;
    }

    @Transactional
    public EntrevistaResponse criar(UUID usuarioId, UUID candidaturaId, EntrevistaRequest request) {
        var candidatura = obterCandidatura(usuarioId, candidaturaId);
        Entrevista entrevista = new Entrevista();
        entrevista.setCandidatura(candidatura);
        aplicar(entrevista, request);
        entrevista = entrevistas.save(entrevista);

        var usuario = usuarios.findById(usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        for (Integer minutos : usuario.getLembretesEntrevistaPadrao()) {
            lembretes.save(new LembreteEntrevista(entrevista, minutos));
        }

        if (candidatura.getStatus() != StatusCandidatura.ENTREVISTADA) {
            Instant agora = Instant.now();
            String anterior = candidatura.getStatus() == null ? null : candidatura.getStatus().name();
            candidatura.setStatus(StatusCandidatura.ENTREVISTADA);
            candidatura.setDataAtualizacao(agora);
            candidaturas.save(candidatura);
            historicos.save(new HistoricoStatus(candidatura, anterior, StatusCandidatura.ENTREVISTADA.name(), agora));
        }
        return resposta(entrevista);
    }

    @Transactional(readOnly = true)
    public List<EntrevistaResponse> listar(UUID usuarioId, UUID candidaturaId) {
        obterCandidatura(usuarioId, candidaturaId);
        return entrevistas.findByCandidaturaIdOrderByDataHoraAsc(candidaturaId).stream()
            .map(this::resposta).toList();
    }

    @Transactional
    public EntrevistaResponse atualizar(UUID usuarioId, UUID candidaturaId, UUID entrevistaId,
                                        EntrevistaRequest request) {
        Entrevista entrevista = obter(usuarioId, candidaturaId, entrevistaId);
        aplicar(entrevista, request);
        return resposta(entrevistas.save(entrevista));
    }

    @Transactional
    public void excluir(UUID usuarioId, UUID candidaturaId, UUID entrevistaId) {
        entrevistas.delete(obter(usuarioId, candidaturaId, entrevistaId));
    }

    @Transactional
    public LembreteEntrevistaResponse adicionarLembrete(UUID usuarioId, UUID candidaturaId,
        UUID entrevistaId, int minutosAntes) {
        Entrevista entrevista = obter(usuarioId, candidaturaId, entrevistaId);
        if (minutosAntes < 1 || minutosAntes > 43200) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O lembrete deve estar entre 1 minuto e 30 dias.");
        }
        if (lembretes.existsByEntrevistaIdAndMinutosAntes(entrevistaId, minutosAntes)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse lembrete já existe.");
        }
        return LembreteEntrevistaResponse.de(lembretes.save(new LembreteEntrevista(entrevista, minutosAntes)));
    }

    @Transactional
    public void removerLembrete(UUID usuarioId, UUID candidaturaId, UUID entrevistaId, UUID lembreteId) {
        obter(usuarioId, candidaturaId, entrevistaId);
        LembreteEntrevista lembrete = lembretes.findByIdAndEntrevistaId(lembreteId, entrevistaId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lembrete não encontrado."));
        lembretes.delete(lembrete);
    }

    @Transactional
    public void removerLembrete(UUID usuarioId, UUID candidaturaId, UUID entrevistaId, int minutosAntes) {
        obter(usuarioId, candidaturaId, entrevistaId);
        LembreteEntrevista lembrete = lembretes.findByEntrevistaIdAndMinutosAntes(entrevistaId, minutosAntes)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lembrete não encontrado."));
        lembretes.delete(lembrete);
    }

    private Entrevista obter(UUID usuarioId, UUID candidaturaId, UUID entrevistaId) {
        obterCandidatura(usuarioId, candidaturaId);
        return entrevistas.findByIdAndCandidaturaIdAndCandidaturaUsuarioId(entrevistaId, candidaturaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entrevista não encontrada."));
    }

    private com.gencand.gencand_api.entity.Candidatura obterCandidatura(UUID usuarioId, UUID candidaturaId) {
        return candidaturas.findByIdAndUsuarioIdAndOcultaFalse(candidaturaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada."));
    }

    private void aplicar(Entrevista entrevista, EntrevistaRequest request) {
        String tipo = request.tipo().trim().toUpperCase(Locale.ROOT);
        if (!TIPOS.contains(tipo)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de entrevista inválido.");
        String plataforma = request.plataformaChamada() == null ? null
            : request.plataformaChamada().trim().toUpperCase(Locale.ROOT);
        if (plataforma != null && !plataforma.isBlank() && !PLATAFORMAS.contains(plataforma)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Plataforma de chamada inválida.");
        }
        if (tipo.equals("OUTRA") && (request.tipoDetalhe() == null || request.tipoDetalhe().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o tipo de entrevista personalizado.");
        }
        if ("OUTRA".equals(plataforma) && (request.plataformaDetalhe() == null || request.plataformaDetalhe().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe a plataforma de chamada personalizada.");
        }
        entrevista.setTipo(tipo);
        entrevista.setTipoDetalhe(normalizar(request.tipoDetalhe()));
        entrevista.setDataHora(request.dataHora());
        entrevista.setPlataformaChamada(normalizar(plataforma));
        entrevista.setPlataformaDetalhe(normalizar(request.plataformaDetalhe()));
        entrevista.setLinkChamada(normalizar(request.linkChamada()));
        entrevista.setEndereco(normalizar(request.endereco()));
    }

    private EntrevistaResponse resposta(Entrevista entrevista) {
        List<LembreteEntrevistaResponse> lista = lembretes.findByEntrevistaIdOrderByMinutosAntesDesc(entrevista.getId())
            .stream().map(LembreteEntrevistaResponse::de).toList();
        return EntrevistaResponse.de(entrevista, lista);
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
