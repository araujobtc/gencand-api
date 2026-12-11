package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.LembreteEntrevista;
import java.util.UUID;

public record LembreteEntrevistaResponse(UUID id, int minutosAntes, boolean enviado) {
    public static LembreteEntrevistaResponse de(LembreteEntrevista lembrete) {
        return new LembreteEntrevistaResponse(lembrete.getId(), lembrete.getMinutosAntes(), lembrete.isEnviado());
    }
}
