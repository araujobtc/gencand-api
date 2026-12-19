package com.gencand.gencand_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Monta um HTML compatível com clientes de e-mail, mantendo também o texto puro
 * enviado pelo Brevo como alternativa para leitores que não exibem HTML.
 */
@Component
public class EmailTemplateService {
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>]+", Pattern.CASE_INSENSITIVE);
    private final String logoUrl;

    public EmailTemplateService(
        @Value("${app.email.logo-url:}") String logoUrl,
        @Value("${app.email.frontend-url:http://localhost:5173}") String frontendUrl
    ) {
        String base = frontendUrl == null ? "" : frontendUrl.replaceAll("/+$", "");
        this.logoUrl = logoUrl == null || logoUrl.isBlank()
            ? base + "/assets/brand/gencand-icon-light.svg"
            : logoUrl.trim();
    }

    public String renderizar(String assunto, String mensagem) {
        String titulo = escapar(assunto == null || assunto.isBlank() ? "Uma mensagem para você" : assunto);
        String conteudo = mensagem == null ? "" : mensagem;
        Matcher matcher = URL.matcher(conteudo);
        StringBuilder corpo = new StringBuilder();
        String linkPrincipal = null;
        int inicio = 0;

        while (matcher.find()) {
            String url = matcher.group();
            String antes = conteudo.substring(inicio, matcher.start());
            corpo.append(formatarTexto(antes));
            if (linkPrincipal == null) {
                linkPrincipal = url;
            } else {
                corpo.append("<a href=\"").append(escapar(url))
                    .append("\" style=\"color:#3157D5;text-decoration:underline;word-break:break-word;\">")
                    .append(escapar(url)).append("</a>");
            }
            inicio = matcher.end();
        }
        corpo.append(formatarTexto(conteudo.substring(inicio)));

        String botao = linkPrincipal == null ? "" :
            "<tr><td align=\"center\" style=\"padding:8px 0 28px;\">" +
            "<a href=\"" + escapar(linkPrincipal) + "\" " +
            "style=\"display:inline-block;background:#159B91;color:#ffffff;text-decoration:none;" +
            "font-family:Arial,Helvetica,sans-serif;font-size:15px;font-weight:700;" +
            "padding:14px 26px;border-radius:9px;\">Acessar com segurança</a></td></tr>";

        return """
            <!doctype html>
            <html lang="pt-BR">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <meta name="color-scheme" content="light">
              <meta name="supported-color-schemes" content="light">
              <title>%s</title>
            </head>
            <body style="margin:0;padding:0;background:#F3F6FA;">
              <div style="display:none;max-height:0;overflow:hidden;opacity:0;color:transparent;">%s</div>
              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0"
                style="background:#F3F6FA;padding:32px 12px;">
                <tr><td align="center">
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0"
                    style="max-width:600px;">
                    <tr><td align="center" style="padding:4px 0 24px;">
                      <table role="presentation" cellspacing="0" cellpadding="0" border="0">
                        <tr>
                          <td style="vertical-align:middle;padding-right:10px;">
                            <img src="%s" width="48" height="48" alt="GenCand"
                              style="display:block;width:48px;height:48px;border:0;border-radius:11px;">
                          </td>
                          <td style="vertical-align:middle;font-family:Arial,Helvetica,sans-serif;
                            color:#172B4D;font-size:25px;font-weight:700;letter-spacing:-.6px;">GenCand</td>
                        </tr>
                      </table>
                    </td></tr>
                    <tr><td style="background:#ffffff;border:1px solid #E4EAF1;border-radius:16px;
                      padding:36px 34px 12px;">
                      <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0">
                        <tr><td style="font-family:Arial,Helvetica,sans-serif;color:#172B4D;
                          font-size:24px;line-height:1.3;font-weight:700;padding:0 0 20px;">%s</td></tr>
                        <tr><td style="font-family:Arial,Helvetica,sans-serif;color:#46566B;
                          font-size:15px;line-height:1.75;overflow-wrap:anywhere;">%s</td></tr>
                        %s
                      </table>
                    </td></tr>
                    <tr><td align="center" style="padding:22px 12px 0;font-family:Arial,Helvetica,sans-serif;
                      color:#8491A3;font-size:12px;line-height:1.6;">
                      <strong style="color:#536176;">GenCand</strong><br>
                      Sua busca profissional, mais organizada.<br>
                      Se você não reconhece esta mensagem, pode ignorá-la.
                    </td></tr>
                  </table>
                </td></tr>
              </table>
            </body>
            </html>
            """.formatted(titulo, titulo, escapar(logoUrl), titulo, corpo, botao);
    }

    private String formatarTexto(String texto) {
        if (texto.isEmpty()) return "";
        return escapar(texto).replace("\r\n", "\n").replace("\n", "<br>");
    }

    private String escapar(String valor) {
        return valor.replace("&", "&amp;").replace("<", "&lt;")
            .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}
