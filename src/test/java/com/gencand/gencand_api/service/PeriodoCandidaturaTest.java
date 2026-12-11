package com.gencand.gencand_api.service;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class PeriodoCandidaturaTest {
    @Test
    void calculaMes() {
        var periodo = PeriodoCandidatura.calcular(2026, 3, null);
        assertEquals(LocalDate.of(2026, 3, 1), periodo.inicio());
        assertEquals(LocalDate.of(2026, 4, 1), periodo.fimExclusivo());
    }

    @Test
    void calculaSemestre() {
        var primeiro = PeriodoCandidatura.calcular(2026, null, 1);
        var segundo = PeriodoCandidatura.calcular(2026, null, 2);
        assertEquals(LocalDate.of(2026, 1, 1), primeiro.inicio());
        assertEquals(LocalDate.of(2026, 7, 1), primeiro.fimExclusivo());
        assertEquals(LocalDate.of(2026, 7, 1), segundo.inicio());
        assertEquals(LocalDate.of(2027, 1, 1), segundo.fimExclusivo());
    }

    @Test
    void calculaAno() {
        var periodo = PeriodoCandidatura.calcular(2026, null, null);
        assertEquals(LocalDate.of(2026, 1, 1), periodo.inicio());
        assertEquals(LocalDate.of(2027, 1, 1), periodo.fimExclusivo());
    }

    @Test
    void rejeitaMesSemAno() {
        assertThrows(RuntimeException.class, () -> PeriodoCandidatura.calcular(null, 3, null));
    }
}
