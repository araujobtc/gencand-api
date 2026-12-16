package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.AtualizarContatoRequest;
import com.gencand.gencand_api.dto.request.VincularContatoRequest;
import com.gencand.gencand_api.dto.response.ContatoResponse;
import com.gencand.gencand_api.entity.CandidaturaContato;
import com.gencand.gencand_api.entity.Contato;
import com.gencand.gencand_api.repository.CandidaturaContatoRepository;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.ContatoRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ContatoService {
    private final CandidaturaRepository candidaturas;
    private final ContatoRepository contatos;
    private final CandidaturaContatoRepository vinculos;
    private final UsuarioRepository usuarios;

    public ContatoService(CandidaturaRepository candidaturas, ContatoRepository contatos,
        CandidaturaContatoRepository vinculos, UsuarioRepository usuarios) {
        this.candidaturas = candidaturas;
        this.contatos = contatos;
        this.vinculos = vinculos;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<ContatoResponse> listar(UUID usuarioId, UUID candidaturaId) {
        validarCandidatura(usuarioId, candidaturaId);
        return vinculos.findByCandidaturaIdOrderByContatoNomeAsc(candidaturaId)
            .stream().map(ContatoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<ContatoResponse> sugerir(UUID usuarioId, UUID candidaturaId, String termo) {
        validarCandidatura(usuarioId, candidaturaId);
        if (termo == null || termo.isBlank()) return List.of();
        return contatos.buscarSugestoes(usuarioId, termo.trim(), PageRequest.of(0, 10))
            .stream().map(c -> new ContatoResponse(c.getId(), c.getNome(), c.getCargo(),
                c.getEmail(), c.getTelefone(), c.getLinkedin(), null)).toList();
    }

    @Transactional
    public ContatoResponse vincular(UUID usuarioId, UUID candidaturaId, VincularContatoRequest request) {
        var candidatura = obterCandidatura(usuarioId, candidaturaId);
        Contato contato;
        if (request.contatoId() != null) {
            contato = contatos.findByIdAndUsuarioId(request.contatoId(), usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contato não encontrado."));
        } else {
            if (request.nome() == null || request.nome().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Informe o nome ou selecione um contato existente.");
            }
            contato = request.email() == null || request.email().isBlank() ? null
                : contatos.findFirstByUsuarioIdAndEmailIgnoreCase(usuarioId, request.email().trim()).orElse(null);
            if (contato == null) {
                contato = new Contato();
                contato.setUsuario(usuarios.findById(usuarioId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED)));
            }
            aplicar(contato, request.nome(), request.cargo(), request.email(), request.telefone(), request.linkedin());
            contato = contatos.save(contato);
        }
        if (vinculos.findByCandidaturaIdAndContatoId(candidaturaId, contato.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse contato já está vinculado à candidatura.");
        }
        CandidaturaContato vinculo = vinculos.save(new CandidaturaContato(candidatura, contato,
            normalizar(request.observacao())));
        return ContatoResponse.de(vinculo);
    }

    @Transactional
    public ContatoResponse atualizar(UUID usuarioId, UUID candidaturaId, UUID contatoId,
                                     AtualizarContatoRequest request) {
        validarCandidatura(usuarioId, candidaturaId);
        CandidaturaContato vinculo = obterVinculo(candidaturaId, contatoId);
        Contato contato = vinculo.getContato();
        if (request.email() != null && !request.email().isBlank()) {
            contatos.findFirstByUsuarioIdAndEmailIgnoreCase(usuarioId, request.email().trim())
                .filter(outro -> !outro.getId().equals(contatoId))
                .ifPresent(outro -> { throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe outro contato com esse e-mail."); });
        }
        aplicar(contato, request.nome(), request.cargo(), request.email(), request.telefone(), request.linkedin());
        vinculo.setObservacao(normalizar(request.observacao()));
        contatos.save(contato);
        return ContatoResponse.de(vinculo);
    }

    @Transactional
    public ContatoResponse atualizarObservacao(UUID usuarioId, UUID candidaturaId, UUID contatoId, String observacao) {
        validarCandidatura(usuarioId, candidaturaId);
        CandidaturaContato vinculo = obterVinculo(candidaturaId, contatoId);
        vinculo.setObservacao(normalizar(observacao));
        return ContatoResponse.de(vinculo);
    }

    @Transactional
    public void desvincular(UUID usuarioId, UUID candidaturaId, UUID contatoId) {
        validarCandidatura(usuarioId, candidaturaId);
        vinculos.delete(obterVinculo(candidaturaId, contatoId));
    }

    private com.gencand.gencand_api.entity.Candidatura obterCandidatura(UUID usuarioId, UUID candidaturaId) {
        return candidaturas.findByIdAndUsuarioIdAndOcultaFalse(candidaturaId, usuarioId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidatura não encontrada."));
    }

    private void validarCandidatura(UUID usuarioId, UUID candidaturaId) {
        obterCandidatura(usuarioId, candidaturaId);
    }

    private CandidaturaContato obterVinculo(UUID candidaturaId, UUID contatoId) {
        return vinculos.findByCandidaturaIdAndContatoId(candidaturaId, contatoId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contato não vinculado à candidatura."));
    }

    private void aplicar(Contato contato, String nome, String cargo, String email, String telefone, String linkedin) {
        contato.setNome(nome.trim());
        contato.setCargo(normalizar(cargo));
        contato.setEmail(normalizar(email) == null ? null : email.trim().toLowerCase(Locale.ROOT));
        contato.setTelefone(normalizar(telefone));
        contato.setLinkedin(normalizar(linkedin));
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
