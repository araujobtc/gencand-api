package com.gencand.gencand_api.service;

import java.net.URI;
import java.util.Locale;
import java.util.Map;

public final class DominioPlataforma {
    private static final Map<String, String> NOMES_CONHECIDOS = Map.of(
        "gupy.io", "Gupy",
        "linkedin.com", "LinkedIn",
        "indeed.com", "Indeed"
    );

    private DominioPlataforma() {}

    public static String extrair(String link) {
        if (link == null || link.isBlank()) return null;
        try {
            String valor = link.trim();
            if (!valor.matches("(?i)^https?://.*")) valor = "https://" + valor;
            String host = URI.create(valor).getHost();
            if (host == null || host.isBlank()) return null;
            host = host.toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "");
            return host;
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public static String nome(String dominio) {
        if (dominio == null) return null;
        for (var conhecido : NOMES_CONHECIDOS.entrySet()) {
            if (dominio.equals(conhecido.getKey()) || dominio.endsWith("." + conhecido.getKey())) {
                return conhecido.getValue();
            }
        }
        String primeiro = dominio.split("\\.")[0];
        if (primeiro.isBlank()) return dominio;
        return primeiro.substring(0, 1).toUpperCase(Locale.ROOT) + primeiro.substring(1);
    }
}
