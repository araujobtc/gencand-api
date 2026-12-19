package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.request.CandidaturaRequest;
import com.gencand.gencand_api.entity.Candidatura;
import com.gencand.gencand_api.entity.Plataforma;
import com.gencand.gencand_api.entity.Usuario;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.HistoricoStatusRepository;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CandidaturaReconhecimentoPlataformaTest {
    @Test
    void reutilizaPlataformaExistenteMesmoQuandoDominioLegadoContemProtocoloWwwECaminho() {
        CandidaturaRepository candidaturas = mock(CandidaturaRepository.class);
        PlataformaRepository plataformas = mock(PlataformaRepository.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        HistoricoStatusRepository historicos = mock(HistoricoStatusRepository.class);

        UUID usuarioId = UUID.randomUUID();
        Usuario usuario = new Usuario("teste@example.com", "hash");
        Plataforma linkedinExistente = new Plataforma();
        linkedinExistente.setUsuario(usuario);
        linkedinExistente.setNome("Linkedin");
        linkedinExistente.setDominio("https://www.linkedin.com/");

        when(usuarios.findById(usuarioId)).thenReturn(Optional.of(usuario));
        when(plataformas.findByUsuarioId(usuarioId)).thenReturn(List.of(linkedinExistente));
        when(candidaturas.save(any(Candidatura.class)))
            .thenAnswer(invocacao -> invocacao.getArgument(0));

        CandidaturaRequest request = new CandidaturaRequest(
            "Desenvolvedora", "Empresa",
            "https://www.linkedin.com/jobs/view/4500738840/",
            null, LocalDate.of(2026, 12, 19), null
        );

        new CandidaturaService(candidaturas, plataformas, usuarios, historicos)
            .criar(usuarioId, request);

        ArgumentCaptor<Candidatura> candidaturaSalva = ArgumentCaptor.forClass(Candidatura.class);
        verify(candidaturas).save(candidaturaSalva.capture());
        assertSame(linkedinExistente, candidaturaSalva.getValue().getPlataforma());
        verify(plataformas, never()).save(any(Plataforma.class));
    }
}
