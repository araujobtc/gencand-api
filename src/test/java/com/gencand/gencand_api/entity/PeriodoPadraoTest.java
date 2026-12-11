package com.gencand.gencand_api.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PeriodoPadraoTest {
    @Test
    void ofereceMesSemestreEAno() {
        assertArrayEquals(new PeriodoPadrao[] {
            PeriodoPadrao.MES, PeriodoPadrao.SEMESTRE, PeriodoPadrao.ANO
        }, PeriodoPadrao.values());
    }
}
