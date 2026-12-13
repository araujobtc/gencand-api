package com.gencand.gencand_api.dto.request;
import jakarta.validation.constraints.*;
public record RedefinirSenhaRequest(@NotBlank String token,@NotBlank @Size(min=8,max=72) String novaSenha) {}