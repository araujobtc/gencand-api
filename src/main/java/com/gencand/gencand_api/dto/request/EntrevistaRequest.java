package com.gencand.gencand_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record EntrevistaRequest(
    @NotBlank @Size(max = 80) String tipo,
    @Size(max = 120) String tipoDetalhe,
    @NotNull Instant dataHora,
    @Size(max = 120) String plataformaChamada,
    @Size(max = 120) String plataformaDetalhe,
    @Size(max = 2048) String linkChamada,
    @Size(max = 5000) String endereco
) {}
