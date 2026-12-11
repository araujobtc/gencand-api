package com.gencand.gencand_api.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DominioPlataformaTest {
    @Test
    void extraiDominioEReconheceSubdominioConhecido() {
        assertEquals("gupy.io", DominioPlataforma.extrair("https://jobs.gupy.io/vagas/123"));
        assertEquals("linkedin.com", DominioPlataforma.extrair("www.linkedin.com/jobs/view/123"));
    }

    @Test
    void derivaNomeDeDominioDesconhecido() {
        assertEquals("Glassdoor", DominioPlataforma.nome("glassdoor.com"));
    }

    @Test
    void ignoraLinkInvalido() {
        assertNull(DominioPlataforma.extrair("http://"));
    }
}
