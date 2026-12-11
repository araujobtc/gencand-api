package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.HistoricoStatus;
import java.time.Instant;
import java.util.UUID;

public record HistoricoStatusResponse(UUID id, String statusAnterior, String statusNovo, Instant alteradoEm) {
    public static HistoricoStatusResponse de(HistoricoStatus historico) {
        return new HistoricoStatusResponse(historico.getId(), historico.getStatusAnterior(),
            historico.getStatusNovo(), historico.getAlteradoEm());
    }
}
