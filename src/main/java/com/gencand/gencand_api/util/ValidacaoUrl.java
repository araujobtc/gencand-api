package com.gencand.gencand_api.util;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.net.IDN;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

public final class ValidacaoUrl {
    private ValidacaoUrl() {}

    public static String validarLink(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return validarEndereco(valor.trim(), false);
    }

    public static String validarDominio(String valor) {
        if (valor == null || valor.isBlank()) return null;
        return validarEndereco(valor.trim(), true);
    }

    private static String validarEndereco(String valor, boolean dominio) {
        try {
            // Links de vagas e domínios podem ser informados sem protocolo.
            String candidato = valor;
            if (!valor.matches("(?i)^https?://.*")) {
                if (valor.matches("(?i)^[a-z][a-z0-9+.-]*://.*")) {
                    throw new URISyntaxException(valor, "Protocolo não permitido");
                }
                candidato = "https://" + valor;
            }

            URI uri = new URI(candidato);
            String esquema = uri.getScheme();
            if (esquema == null || !(esquema.equalsIgnoreCase("http") || esquema.equalsIgnoreCase("https"))
                || uri.getHost() == null || uri.getUserInfo() != null) {
                throw new URISyntaxException(valor, "Esquema ou host inválido");
            }
            String host = uri.getHost();
            if (host.indexOf('_') >= 0) throw new URISyntaxException(valor, "Host inválido");
            if (!host.startsWith("[") && !host.contains(":")) host = IDN.toASCII(host).toLowerCase(Locale.ROOT);
            else host = host.toLowerCase(Locale.ROOT);
            URI normalizada = new URI(esquema.toLowerCase(Locale.ROOT), null, host, uri.getPort(),
                uri.getPath(), uri.getQuery(), uri.getFragment()).normalize();
            return normalizada.toASCIIString();
        } catch (URISyntaxException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                dominio
                    ? "Informe um domínio válido, com ou sem protocolo http:// ou https://."
                    : "Informe uma URL de vaga válida, com ou sem protocolo http:// ou https://.");
        }
    }
}
