package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.response.PainelResponse;
import com.gencand.gencand_api.entity.StatusCandidatura;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@Service
public class PainelService {
    private static final StatusCandidatura[] STATUS_EM_ANDAMENTO = {
        StatusCandidatura.BANCO_DE_TALENTOS,
        StatusCandidatura.CANDIDATADA,
        StatusCandidatura.ATIVIDADE_PENDENTE,
        StatusCandidatura.ATIVIDADE_REALIZADA,
        StatusCandidatura.ENTREVISTADA,
        StatusCandidatura.AGUARDANDO_RESULTADO
    };

    private final CandidaturaRepository candidaturas;

    public PainelService(CandidaturaRepository candidaturas) {
        this.candidaturas = candidaturas;
    }

    @Transactional(readOnly = true)
    public PainelResponse consultar(UUID usuarioId) {
        Map<StatusCandidatura, Long> totais = new EnumMap<>(StatusCandidatura.class);
        for (StatusCandidatura status : StatusCandidatura.values()) {
            totais.put(status, 0L);
        }

        for (Object[] linha : candidaturas.contarCandidaturasPorStatus(usuarioId)) {
            if (linha[0] != null) {
                StatusCandidatura status = (StatusCandidatura) linha[0];
                totais.put(status, ((Number) linha[1]).longValue());
            }
        }

        long emAndamento = 0;
        for (StatusCandidatura status : STATUS_EM_ANDAMENTO) {
            emAndamento += totais.get(status);
        }

        return new PainelResponse(
            candidaturas.countByUsuarioIdAndOcultaFalse(usuarioId),
            candidaturas.contarEntrevistasRealizadas(usuarioId),
            emAndamento,
            Map.copyOf(totais)
        );
    }
}
