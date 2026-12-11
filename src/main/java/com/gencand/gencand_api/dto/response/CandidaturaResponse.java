package com.gencand.gencand_api.dto.response;

import com.gencand.gencand_api.entity.Candidatura;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CandidaturaResponse(
    UUID id, String titulo, String empresa, String link, UUID plataformaId, String plataformaNome,
    LocalDate dataCandidatura, Instant dataAtualizacao, String status, String observacao, boolean oculta
) {
    public static CandidaturaResponse de(Candidatura candidatura) {
        var plataforma = candidatura.getPlataforma();
        return new CandidaturaResponse(
            candidatura.getId(), candidatura.getTitulo(), candidatura.getEmpresa(),
            candidatura.getLink(), plataforma == null ? null : plataforma.getId(),
            plataforma == null ? null : plataforma.getNome(), candidatura.getDataCandidatura(),
            candidatura.getDataAtualizacao(),
            candidatura.getStatus() == null ? null : candidatura.getStatus().name(),
            candidatura.getObservacao(), candidatura.isOculta()
        );
    }
}
