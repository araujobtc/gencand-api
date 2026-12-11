package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.Candidatura;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import com.gencand.gencand_api.repository.HistoricoStatusRepository;
import com.gencand.gencand_api.repository.PlataformaRepository;
import com.gencand.gencand_api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CandidaturaVerificacaoTest {
    @Test
    void atualizaDataSemAlterarStatus() {
        var candidaturas = mock(CandidaturaRepository.class);
        var plataformas = mock(PlataformaRepository.class);
        var usuarios = mock(UsuarioRepository.class);
        var historicos = mock(HistoricoStatusRepository.class);
        UUID usuarioId = UUID.randomUUID();
        UUID candidaturaId = UUID.randomUUID();
        Candidatura candidatura = new Candidatura();
        candidatura.setTitulo("Pessoa desenvolvedora");
        candidatura.setEmpresa("Empresa");
        candidatura.setDataAtualizacao(Instant.parse("2026-01-01T00:00:00Z"));
        when(candidaturas.findByIdAndUsuarioIdAndOcultaFalse(candidaturaId, usuarioId))
            .thenReturn(Optional.of(candidatura));
        when(candidaturas.save(candidatura)).thenReturn(candidatura);

        var resposta = new CandidaturaService(candidaturas, plataformas, usuarios, historicos)
            .verificarHoje(usuarioId, candidaturaId);

        assertEquals(null, resposta.status());
        assertTrue(resposta.dataAtualizacao().isAfter(Instant.parse("2026-01-01T00:00:00Z")));
        verify(historicos, never()).save(any());
    }
}
