package com.gencand.gencand_api.repository;

import com.gencand.gencand_api.entity.Contato;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContatoRepository extends JpaRepository<Contato, UUID> {
    Optional<Contato> findByIdAndUsuarioId(UUID id, UUID usuarioId);
    Optional<Contato> findFirstByUsuarioIdAndEmailIgnoreCase(UUID usuarioId, String email);

    @Query("select c from Contato c where c.usuario.id = :usuarioId and " +
        "(lower(c.nome) like lower(concat('%', :termo, '%')) or " +
        "lower(coalesce(c.email, '')) like lower(concat('%', :termo, '%'))) " +
        "order by c.nome")
    List<Contato> buscarSugestoes(@Param("usuarioId") UUID usuarioId,
        @Param("termo") String termo, Pageable pageable);
}
