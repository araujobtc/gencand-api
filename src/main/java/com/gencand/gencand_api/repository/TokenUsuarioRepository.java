package com.gencand.gencand_api.repository;

import com.gencand.gencand_api.entity.TipoTokenUsuario;
import com.gencand.gencand_api.entity.TokenUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TokenUsuarioRepository extends JpaRepository<TokenUsuario, UUID> {
    Optional<TokenUsuario> findByTokenHashAndTipoAndUsadoFalse(String tokenHash, TipoTokenUsuario tipo);
    List<TokenUsuario> findByUsuarioIdAndTipoAndUsadoFalse(UUID usuarioId, TipoTokenUsuario tipo);
    long countByIpOrigemAndTipoAndCriadoEmAfter(String ipOrigem, TipoTokenUsuario tipo, Instant desde);
    long countByUsuarioIdAndTipoAndCriadoEmAfter(UUID usuarioId, TipoTokenUsuario tipo, Instant desde);
    long deleteByExpiraEmBefore(Instant instante);
}
