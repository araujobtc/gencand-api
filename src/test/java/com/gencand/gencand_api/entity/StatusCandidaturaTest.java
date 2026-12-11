package com.gencand.gencand_api.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StatusCandidaturaTest {
    @Test
    void deveConterTodosOsStatusDefinidosNoPlanejamento() {
        assertEquals(11, StatusCandidatura.values().length);
        assertNotNull(StatusCandidatura.valueOf("BANCO_DE_TALENTOS"));
        assertNotNull(StatusCandidatura.valueOf("CANDIDATADA"));
        assertNotNull(StatusCandidatura.valueOf("ATIVIDADE_PENDENTE"));
        assertNotNull(StatusCandidatura.valueOf("ATIVIDADE_REALIZADA"));
        assertNotNull(StatusCandidatura.valueOf("ENTREVISTADA"));
        assertNotNull(StatusCandidatura.valueOf("AGUARDANDO_RESULTADO"));
        assertNotNull(StatusCandidatura.valueOf("PASSEI"));
        assertNotNull(StatusCandidatura.valueOf("NAO_PASSEI"));
        assertNotNull(StatusCandidatura.valueOf("VAGA_ENCERRADA"));
        assertNotNull(StatusCandidatura.valueOf("SUMIU"));
        assertNotNull(StatusCandidatura.valueOf("DESISTI"));
    }
}
