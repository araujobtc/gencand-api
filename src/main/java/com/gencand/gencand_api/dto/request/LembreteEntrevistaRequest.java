package com.gencand.gencand_api.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LembreteEntrevistaRequest(@NotNull @Min(1) @Max(43200) Integer minutosAntes) {}
