package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.FrequenciaAlerta;
import com.gencand.gencand_api.entity.PeriodoPadrao;
import com.gencand.gencand_api.entity.Usuario;
import java.util.List;

public record ConfiguracaoResponse(
    PeriodoPadrao periodoPadrao,
    List<Integer> lembretesEntrevistaMinutos,
    int diasParaParada,
    FrequenciaAlerta frequenciaEmail,
    FrequenciaAlerta frequenciaCelular,
    String diaSemanaResumo
) {
    public static ConfiguracaoResponse de(Usuario usuario) {
        return new ConfiguracaoResponse(PeriodoPadrao.valueOf(usuario.getPeriodoPadrao()),
            usuario.getLembretesEntrevistaPadrao(), usuario.getDiasParaParada(),
            FrequenciaAlerta.valueOf(usuario.getFreqEmail()),
            FrequenciaAlerta.valueOf(usuario.getFreqCelular()), usuario.getDiaSemanaResumo());
    }
}
