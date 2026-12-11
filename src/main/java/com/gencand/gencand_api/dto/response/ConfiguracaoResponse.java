package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.PeriodoPadrao;
import com.gencand.gencand_api.entity.Usuario;
import java.util.List;

public record ConfiguracaoResponse(PeriodoPadrao periodoPadrao, List<Integer> lembretesEntrevistaMinutos) {
    public static ConfiguracaoResponse de(Usuario usuario) {
        return new ConfiguracaoResponse(PeriodoPadrao.valueOf(usuario.getPeriodoPadrao()),
            usuario.getLembretesEntrevistaPadrao());
    }
}
