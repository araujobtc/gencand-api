package com.gencand.gencand_api.repository;

import com.gencand.gencand_api.entity.Plataforma;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlataformaRepository extends JpaRepository<Plataforma, UUID> {
    List<Plataforma> findByUsuarioId(UUID usuarioId);
    List<Plataforma> findByUsuarioIdOrderByNomeAsc(UUID usuarioId);
    List<Plataforma> findByUsuarioIdAndOcultaFalseOrderByNomeAsc(UUID usuarioId);
    boolean existsByUsuarioIdAndNomeIgnoreCase(UUID usuarioId, String nome);
    Optional<Plataforma> findByUsuarioIdAndNomeIgnoreCase(UUID usuarioId, String nome);
    boolean existsByIdAndUsuarioId(UUID id, UUID usuarioId);
    Optional<Plataforma> findByUsuarioIdAndDominioIgnoreCase(UUID usuarioId, String dominio);
    Optional<Plataforma> findByIdAndUsuarioId(UUID id, UUID usuarioId);
}
