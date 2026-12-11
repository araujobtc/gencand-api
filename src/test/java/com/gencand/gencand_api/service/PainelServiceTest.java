package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.StatusCandidatura;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PainelServiceTest {
    @Test
    void preencheStatusSemOcorrenciasComZeroECalculaTotais() {
        CandidaturaRepository repository = mock(CandidaturaRepository.class);
        UUID usuarioId = UUID.randomUUID();
        when(repository.contarCandidaturasPorStatus(usuarioId)).thenReturn(List.of(
            new Object[] { StatusCandidatura.CANDIDATADA, 3L },
            new Object[] { StatusCandidatura.ENTREVISTADA, 2L },
            new Object[] { StatusCandidatura.PASSEI, 1L }
        ));
        when(repository.countByUsuarioIdAndOcultaFalse(usuarioId)).thenReturn(6L);
        when(repository.contarEntrevistasRealizadas(usuarioId)).thenReturn(4L);

        var resposta = new PainelService(repository).consultar(usuarioId);

        assertEquals(6L, resposta.totalCandidaturas());
        assertEquals(4L, resposta.entrevistasRealizadas());
        assertEquals(5L, resposta.emAndamento());
        assertEquals(3L, resposta.candidaturasPorStatus().get(StatusCandidatura.CANDIDATADA));
        assertEquals(0L, resposta.candidaturasPorStatus().get(StatusCandidatura.DESISTI));
        assertEquals(11, resposta.candidaturasPorStatus().size());
    }
}
