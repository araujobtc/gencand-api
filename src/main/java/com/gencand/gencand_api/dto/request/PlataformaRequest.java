package com.gencand.gencand_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlataformaRequest(
    @NotBlank @Size(max = 120) String nome,
    @Size(max = 255) String dominio,
    @Size(max = 2048) String link,
    @Size(max = 5000) String observacao
) {}
