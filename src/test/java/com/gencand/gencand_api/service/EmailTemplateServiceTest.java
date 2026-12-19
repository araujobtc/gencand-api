package com.gencand.gencand_api.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailTemplateServiceTest {
    private final EmailTemplateService templates = new EmailTemplateService(
        "", "https://gencand.example"
    );

    @Test
    void renderizaIdentidadeVisualELinkDeAcao() {
        String html = templates.renderizar(
            "Confirme seu e-mail - GenCand",
            "Olá!\n\nConfirme seu endereço:\nhttps://gencand.example/confirmar-email?token=abc"
        );

        assertAll(
            () -> assertTrue(html.contains("GenCand")),
            () -> assertTrue(html.contains("gencand-icon-light.svg")),
            () -> assertTrue(html.contains("https://gencand.example/confirmar-email?token=abc")),
            () -> assertTrue(html.contains("Acessar com segurança")),
            () -> assertTrue(html.contains("background:#159B91"))
        );
    }

    @Test
    void escapaConteudoDinamicoAntesDeInserirNoHtml() {
        String html = templates.renderizar(
            "<script>alert(1)</script>",
            "Empresa <b>falsa</b> & companhia"
        );

        assertAll(
            () -> assertTrue(html.contains("&lt;script&gt;alert(1)&lt;/script&gt;")),
            () -> assertTrue(html.contains("Empresa &lt;b&gt;falsa&lt;/b&gt; &amp; companhia")),
            () -> assertFalse(html.contains("<script>")),
            () -> assertFalse(html.contains("<b>falsa</b>"))
        );
    }
}
