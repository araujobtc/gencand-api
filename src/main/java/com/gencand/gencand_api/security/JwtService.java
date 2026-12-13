package com.gencand.gencand_api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;

    public JwtService(
        @Value("${security.jwt.secret}") String secret,
        @Value("${security.jwt.expiration-ms}") long expirationMs
    ) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("A variável JWT_SECRET precisa ser configurada.");
        }
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
        if (expirationMs <= 0) {
            throw new IllegalArgumentException("A validade do JWT deve ser positiva.");
        }
    }

    public String gerarToken(UUID usuarioId, String email) {
        return gerarToken(usuarioId, email, 0);
    }

    public String gerarToken(UUID usuarioId, String email, int versaoToken) {
        Instant agora = Instant.now();
        return Jwts.builder()
            .subject(usuarioId.toString())
            .claim("email", email)
            .claim("versaoToken", versaoToken)
            .issuedAt(Date.from(agora))
            .expiration(Date.from(agora.plusMillis(expirationMs)))
            .signWith(key)
            .compact();
    }

    public Claims validarToken(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}