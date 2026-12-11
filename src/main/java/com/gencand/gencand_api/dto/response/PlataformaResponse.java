package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.Plataforma;
import java.util.UUID;

public record PlataformaResponse(UUID id, String nome, String dominio, String link,
                                 String observacao, boolean oculta) {
    public static PlataformaResponse de(Plataforma plataforma) {
        return new PlataformaResponse(plataforma.getId(), plataforma.getNome(),
            plataforma.getDominio(), plataforma.getLink(), plataforma.getObservacao(),
            plataforma.isOculta());
    }
}
