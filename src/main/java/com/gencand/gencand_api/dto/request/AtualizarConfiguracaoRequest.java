package com.gencand.gencand_api.dto.request;

import com.gencand.gencand_api.entity.FrequenciaAlerta;
import com.gencand.gencand_api.entity.PeriodoPadrao;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record AtualizarConfiguracaoRequest(
    @NotNull PeriodoPadrao periodoPadrao,
    @Size(max = 10) List<@NotNull @Min(1) @Max(43200) Integer> lembretesEntrevistaMinutos,
    @Min(1) @Max(365) Integer diasParaParada,
    FrequenciaAlerta frequenciaEmail,
    FrequenciaAlerta frequenciaCelular,
    String diaSemanaResumo
) {}
