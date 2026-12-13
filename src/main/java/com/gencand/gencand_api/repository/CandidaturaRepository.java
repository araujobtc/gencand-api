package com.gencand.gencand_api.repository;

import com.gencand.gencand_api.entity.Candidatura;
import com.gencand.gencand_api.entity.StatusCandidatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CandidaturaRepository extends JpaRepository<Candidatura, UUID>,
    JpaSpecificationExecutor<Candidatura> {

    @EntityGraph(attributePaths = "plataforma")
    Page<Candidatura> findByUsuarioIdAndOculta(UUID usuarioId, boolean oculta, Pageable pageable);

    @EntityGraph(attributePaths = "plataforma")
    Optional<Candidatura> findByIdAndUsuarioIdAndOcultaFalse(UUID id, UUID usuarioId);

    Optional<Candidatura> findByIdAndUsuarioId(UUID id, UUID usuarioId);
    List<Candidatura> findByUsuarioId(UUID usuarioId);
    boolean existsByIdAndUsuarioId(UUID id, UUID usuarioId);
    long countByUsuarioIdAndOcultaFalse(UUID usuarioId);
    List<Candidatura> findByPlataformaIdAndUsuarioId(UUID plataformaId, UUID usuarioId);

    @Query("select c from Candidatura c where c.usuario.id = :usuarioId and c.oculta = false " +
        "and c.dataAtualizacao <= :limite and c.status in :statuses order by c.dataAtualizacao asc")
    List<Candidatura> buscarParadas(@Param("usuarioId") UUID usuarioId,
        @Param("limite") Instant limite, @Param("statuses") List<StatusCandidatura> statuses);

    @Query("select c from Candidatura c where c.usuario.id = :usuarioId and c.oculta = false " +
        "and c.status is null order by c.dataCandidatura asc")
    List<Candidatura> buscarSemStatus(@Param("usuarioId") UUID usuarioId);

    @Query("select c.status, count(c.id) from Candidatura c " +
        "where c.usuario.id = :usuarioId and c.oculta = false group by c.status")
    List<Object[]> contarCandidaturasPorStatus(@Param("usuarioId") UUID usuarioId);

    @Query(value = "select count(e.id) from entrevista e " +
        "inner join candidatura c on c.id = e.candidatura_id " +
        "where c.usuario_id = :usuarioId and c.oculta = false " +
        "and e.data_hora <= CURRENT_TIMESTAMP", nativeQuery = true)
    long contarEntrevistasRealizadas(@Param("usuarioId") UUID usuarioId);

    @Query("select c.status, count(c.id) from Candidatura c where c.usuario.id = :usuarioId " +
        "and c.oculta = false and c.dataCandidatura between :inicio and :fim group by c.status")
    List<Object[]> resumirPorStatus(@Param("usuarioId") UUID usuarioId,
        @Param("inicio") java.time.LocalDate inicio, @Param("fim") java.time.LocalDate fim);

}
