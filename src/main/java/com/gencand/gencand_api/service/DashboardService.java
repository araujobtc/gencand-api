package com.gencand.gencand_api.service;

import com.gencand.gencand_api.dto.response.DashboardResponse;
import com.gencand.gencand_api.repository.CandidaturaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class DashboardService {
    private final CandidaturaRepository candidaturas;
    public DashboardService(CandidaturaRepository candidaturas) { this.candidaturas = candidaturas; }

    @Transactional(readOnly = true)
    public DashboardResponse resumo(UUID usuarioId, LocalDate inicio, LocalDate fim) {
        LocalDate dataInicio = inicio == null ? LocalDate.of(1900, 1, 1) : inicio;
        LocalDate dataFim = fim == null ? LocalDate.of(9999, 12, 31) : fim;
        if (dataInicio.isAfter(dataFim)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "A data inicial deve ser anterior ou igual à data final.");
        }
        Map<String, Long> porStatus = new LinkedHashMap<>();
        for (Object[] linha : candidaturas.resumirPorStatus(usuarioId, dataInicio, dataFim)) {
            String status = linha[0] == null ? "SEM_STATUS" : linha[0].toString();
            porStatus.put(status, ((Number) linha[1]).longValue());
        }
        long total = porStatus.values().stream().mapToLong(Long::longValue).sum();
        return new DashboardResponse(total, Map.copyOf(porStatus), dataInicio, dataFim);
    }
}