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
    private static String validarEndereco(String valor, boolean aceitarDominioSemEsquema) {
        try {
            String candidato = valor;
            if (aceitarDominioSemEsquema && !valor.contains("://")) candidato = "https://" + valor;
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
                aceitarDominioSemEsquema
                    ? "Informe um domínio válido, sem esquema ou usando http:// ou https://"
                    : "O link deve ser uma URL válida iniciada por http:// ou https://");
        }
    }
}