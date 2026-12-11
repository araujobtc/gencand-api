package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.Entrevista;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EntrevistaResponse(
    UUID id, String tipo, String tipoDetalhe, Instant dataHora,
    String plataformaChamada, String plataformaDetalhe, String linkChamada,
    String endereco, List<LembreteEntrevistaResponse> lembretes
) {
    public static EntrevistaResponse de(Entrevista entrevista, List<LembreteEntrevistaResponse> lembretes) {
        return new EntrevistaResponse(entrevista.getId(), entrevista.getTipo(), entrevista.getTipoDetalhe(),
            entrevista.getDataHora(), entrevista.getPlataformaChamada(), entrevista.getPlataformaDetalhe(),
            entrevista.getLinkChamada(), entrevista.getEndereco(), lembretes);
    }
}
