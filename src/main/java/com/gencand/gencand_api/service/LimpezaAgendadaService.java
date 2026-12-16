package com.gencand.gencand_api.service;

import com.gencand.gencand_api.repository.TentativaLoginRepository;
import com.gencand.gencand_api.repository.TokenUsuarioRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class LimpezaAgendadaService {
    private final TokenUsuarioRepository tokens;
    private final TentativaLoginRepository tentativas;

    public LimpezaAgendadaService(TokenUsuarioRepository tokens, TentativaLoginRepository tentativas) {
        this.tokens = tokens;
        this.tentativas = tentativas;
    }

    @Scheduled(cron = "0 20 3 * * *", zone = "America/Sao_Paulo")
    @Transactional
    public void removerRegistrosExpirados() {
        Instant agora = Instant.now();
        tokens.deleteByExpiraEmBefore(agora);
        tentativas.excluirAntigas(agora.minus(Duration.ofDays(1)), agora);
    }
}
