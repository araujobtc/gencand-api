package com.gencand.gencand_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record CandidaturaRequest(
    @NotBlank @Size(max = 255) String titulo,
    @NotBlank @Size(max = 255) String empresa,
    @Size(max = 2048) String link,
    UUID plataformaId,
    LocalDate dataCandidatura,
    @Size(max = 10000) String observacao
) {}
