package com.gencand.gencand_api.service;

import com.gencand.gencand_api.entity.TentativaLogin;
import com.gencand.gencand_api.repository.TentativaLoginRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

@Service
public class TentativaLoginService {
    private static final int LIMITE_CONTA = 5;
    private static final int LIMITE_IP = 20;
    private final TentativaLoginRepository tentativas;

    public TentativaLoginService(TentativaLoginRepository tentativas) {
        this.tentativas = tentativas;
    }

    @Transactional(readOnly = true)
    public boolean estaBloqueado(String email, String ip) {
        Instant agora = Instant.now();
        return chaves(email, ip).stream()
            .map(tentativas::findById)
            .flatMap(Optional::stream)
            .map(TentativaLogin::getBloqueadoAte)
            .anyMatch(data -> data != null && data.isAfter(agora));
    }

    @Transactional
    public void registrarFalha(String email, String ip) {
        tentativas.registrarFalha(chave("conta:" + normalizar(email)), LIMITE_CONTA);
        tentativas.registrarFalha(chave("ip:" + normalizarIp(ip)), LIMITE_IP);
    }

    @Transactional
    public void limpar(String email, String ip) {
        tentativas.limpar(chaves(email, ip));
    }

    private List<String> chaves(String email, String ip) {
        return List.of(chave("conta:" + normalizar(email)), chave("ip:" + normalizarIp(ip)));
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private String normalizarIp(String ip) {
        return ip == null || ip.isBlank() ? "desconhecido" : ip.trim();
    }

    private String chave(String valor) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(valor.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível gerar a chave de controle de login.", e);
        }
    }
}