package com.gencand.gencand_api.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;

public record PeriodoCandidatura(LocalDate inicio, LocalDate fimExclusivo) {
    public static PeriodoCandidatura calcular(Integer ano, Integer mes, Integer semestre) {
        if (mes != null && semestre != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Informe mês ou semestre, não os dois.");
        }
        if ((mes != null || semestre != null) && ano == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "O ano é obrigatório quando o filtro usa mês ou semestre.");
        }
        if (ano == null) return null;
        if (ano < 1900 || ano > 9999) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ano fora do intervalo permitido.");
        }
        if (mes != null) {
            if (mes < 1 || mes > 12) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mês deve estar entre 1 e 12.");
            }
            LocalDate inicio = LocalDate.of(ano, mes, 1);
            return new PeriodoCandidatura(inicio, inicio.plusMonths(1));
        }
        if (semestre != null) {
            if (semestre != 1 && semestre != 2) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Semestre deve ser 1 ou 2.");
            }
            LocalDate inicio = LocalDate.of(ano, semestre == 1 ? 1 : 7, 1);
            return new PeriodoCandidatura(inicio, inicio.plusMonths(6));
        }
        LocalDate inicio = LocalDate.of(ano, 1, 1);
        return new PeriodoCandidatura(inicio, inicio.plusYears(1));
    }
}
