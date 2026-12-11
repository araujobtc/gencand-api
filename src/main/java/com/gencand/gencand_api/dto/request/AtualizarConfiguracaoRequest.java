package com.gencand.gencand_api.dto.request;

import com.gencand.gencand_api.entity.PeriodoPadrao;
import jakarta.validation.constraints.NotNull;

public record AtualizarConfiguracaoRequest(@NotNull PeriodoPadrao periodoPadrao) {}
