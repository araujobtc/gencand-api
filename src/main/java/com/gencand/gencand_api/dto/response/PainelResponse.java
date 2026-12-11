package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.StatusCandidatura;
import java.util.Map;

public record PainelResponse(
    long totalCandidaturas,
    long entrevistasRealizadas,
    long emAndamento,
    Map<StatusCandidatura, Long> candidaturasPorStatus
) {}
