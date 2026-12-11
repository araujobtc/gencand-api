package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.PeriodoPadrao;
import com.gencand.gencand_api.entity.Usuario;

public record ConfiguracaoResponse(PeriodoPadrao periodoPadrao) {
    public static ConfiguracaoResponse de(Usuario usuario) {
        return new ConfiguracaoResponse(PeriodoPadrao.valueOf(usuario.getPeriodoPadrao()));
    }
}
