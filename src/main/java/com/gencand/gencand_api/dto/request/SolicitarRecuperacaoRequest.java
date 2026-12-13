package com.gencand.gencand_api.dto.request;
import jakarta.validation.constraints.*;
public record SolicitarRecuperacaoRequest(@NotBlank @Email @Size(max=254) String email) {}