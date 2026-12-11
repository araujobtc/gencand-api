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
            return canonico(host.toLowerCase(Locale.ROOT).replaceFirst("^www\\.", ""));
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    public static String canonico(String dominio) {
        if (dominio == null) return null;
        String host = dominio.trim().toLowerCase(Locale.ROOT).replaceFirst("^www\\.", "");
        for (String conhecido : NOMES_CONHECIDOS.keySet()) {
            if (host.equals(conhecido) || host.endsWith("." + conhecido)) return conhecido;
        }
        return host;
    }

    public static String nome(String dominio) {
        if (dominio == null) return null;
        String host = canonico(dominio);
        String conhecido = NOMES_CONHECIDOS.get(host);
        if (conhecido != null) return conhecido;
        String primeiro = host.split("\\.")[0];
        if (primeiro.isBlank()) return host;
        return primeiro.substring(0, 1).toUpperCase(Locale.ROOT) + primeiro.substring(1);
    }
}
