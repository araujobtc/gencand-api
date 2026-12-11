package com.gencand.gencand_api.dto.request;

import com.gencand.gencand_api.entity.StatusCandidatura;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(@NotNull StatusCandidatura status) {}
