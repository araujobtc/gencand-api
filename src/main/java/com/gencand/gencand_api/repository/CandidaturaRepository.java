package com.gencand.gencand_api.repository;

import com.gencand.gencand_api.entity.Candidatura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface CandidaturaRepository extends JpaRepository<Candidatura, UUID> {
    @EntityGraph(attributePaths = "plataforma")
    Page<Candidatura> findByUsuarioIdAndOculta(UUID usuarioId, boolean oculta, Pageable pageable);

    @EntityGraph(attributePaths = "plataforma")
    Optional<Candidatura> findByIdAndUsuarioIdAndOcultaFalse(UUID id, UUID usuarioId);

    Optional<Candidatura> findByIdAndUsuarioId(UUID id, UUID usuarioId);
    boolean existsByIdAndUsuarioId(UUID id, UUID usuarioId);
}
