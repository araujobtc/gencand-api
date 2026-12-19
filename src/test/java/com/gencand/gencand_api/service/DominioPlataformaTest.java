package com.gencand.gencand_api.service;

import com.gencand.gencand_api.util.ValidacaoUrl;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DominioPlataformaTest {
    @Test
    void extraiDominioDeUrlsDeVagasComDiferentesProtocolosEFormatos() {
        assertEquals("linkedin.com", DominioPlataforma.extrair(
            "https://www.linkedin.com/jobs/view/4500738840/"));
        assertEquals("linkedin.com", DominioPlataforma.extrair(
            "http://linkedin.com/jobs/view/4500738840/"));
        assertEquals("linkedin.com", DominioPlataforma.extrair(
            "www.linkedin.com/jobs/view/4500738840/"));
        assertEquals("linkedin.com", DominioPlataforma.extrair(
            "linkedin.com/jobs/view/4500738840/"));
        assertEquals("linkedin.com", DominioPlataforma.extrair(
            "https://linkedin.com/jobs/view/123?trk=abc#detalhes"));
    }

    @Test
    void canonicalizaDominioCompletoJaSalvoNoBanco() {
        assertEquals("linkedin.com", DominioPlataforma.canonico("https://www.linkedin.com/"));
        assertEquals("linkedin.com", DominioPlataforma.canonico("www.linkedin.com"));
        assertEquals("linkedin.com", DominioPlataforma.canonico("linkedin.com"));
    }

    @Test
    void reconheceSubdominioDePlataformaConhecida() {
        assertEquals("gupy.io", DominioPlataforma.extrair("https://jobs.gupy.io/vagas/123"));
    }

    @Test
    void aceitaUrlDeVagaSemProtocolo() {
        assertEquals("https://www.linkedin.com/jobs/view/123",
            ValidacaoUrl.validarLink("www.linkedin.com/jobs/view/123"));
        assertEquals("https://linkedin.com/jobs/view/123",
            ValidacaoUrl.validarLink("linkedin.com/jobs/view/123"));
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
