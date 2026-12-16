package com.gencand.gencand_api.repository;

import com.gencand.gencand_api.entity.LembreteEntrevista;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LembreteEntrevistaRepository extends JpaRepository<LembreteEntrevista, UUID> {
    List<LembreteEntrevista> findByEntrevistaIdOrderByMinutosAntesDesc(UUID entrevistaId);

    boolean existsByEntrevistaIdAndMinutosAntes(UUID entrevistaId, int minutosAntes);

    Optional<LembreteEntrevista> findByIdAndEntrevistaId(UUID id, UUID entrevistaId);

    Optional<LembreteEntrevista> findByEntrevistaIdAndMinutosAntes(UUID entrevistaId, int minutosAntes);

    @Query(value = "select l.* from lembrete_entrevista l " +
        "join entrevista e on e.id = l.entrevista_id " +
        "where l.enviado = false and e.data_hora > now() " +
        "and e.data_hora - (l.minutos_antes * interval '1 minute') <= now() " +
        "order by e.data_hora asc", nativeQuery = true)
    List<LembreteEntrevista> buscarPendentesDeEnvio();
}
