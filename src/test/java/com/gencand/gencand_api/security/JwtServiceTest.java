package com.gencand.gencand_api.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void deveGerarTokenComIdentificadorDoUsuarioEEmail() {
        String secret = Base64.getEncoder().encodeToString(
            "chave-de-teste-com-mais-de-trinta-e-dois-bytes".getBytes());
        JwtService service = new JwtService(secret, 3_600_000);
        UUID usuarioId = UUID.randomUUID();

        Claims claims = service.validarToken(service.gerarToken(usuarioId, "teste@gencand.dev"));

        assertEquals(usuarioId.toString(), claims.getSubject());
        assertEquals("teste@gencand.dev", claims.get("email", String.class));
        assertNotNull(claims.getExpiration());
    }
}
