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

    /**
     * Extrai e canonicaliza o host de uma URL de vaga ou de um domínio cadastrado.
     * Aceita URLs com ou sem protocolo e ignora caminho, query, fragmento e www.
     */
    public static String extrair(String endereco) {
        return canonico(endereco);
    }

    public static String canonico(String endereco) {
        if (endereco == null || endereco.isBlank()) return null;
        try {
            String valor = endereco.trim();
            if (!valor.matches("(?i)^https?://.*")) valor = "https://" + valor;
            String host = URI.create(valor).getHost();
            if (host == null || host.isBlank()) return null;
            return canonicoHost(host);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private static String canonicoHost(String host) {
        String normalizado = host.toLowerCase(Locale.ROOT)
            .replaceFirst("^www\\.", "")
            .replaceFirst("\\.$", "");
        for (String conhecido : NOMES_CONHECIDOS.keySet()) {
            if (normalizado.equals(conhecido) || normalizado.endsWith("." + conhecido)) {
                return conhecido;
            }
        }
        return normalizado;
    }

    public static String nome(String dominio) {
        if (dominio == null) return null;
        String host = canonico(dominio);
        if (host == null || host.isBlank()) return null;
        String conhecido = NOMES_CONHECIDOS.get(host);
        if (conhecido != null) return conhecido;
        String primeiro = host.split("\\.")[0];
        if (primeiro.isBlank()) return host;
        return primeiro.substring(0, 1).toUpperCase(Locale.ROOT) + primeiro.substring(1);
    }
}
