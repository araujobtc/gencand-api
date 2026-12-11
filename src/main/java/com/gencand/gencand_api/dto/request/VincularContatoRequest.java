package com.gencand.gencand_api.dto.request;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import java.util.UUID;

public record VincularContatoRequest(
    UUID contatoId,
    @Size(max = 180) String nome,
    @Size(max = 120) String cargo,
    @Email @Size(max = 254) String email,
    @Size(max = 40) String telefone,
    @Size(max = 2048) String linkedin,
    @Size(max = 5000) String observacao
) {}
