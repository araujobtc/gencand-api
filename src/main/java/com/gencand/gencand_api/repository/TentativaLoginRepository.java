package com.gencand.gencand_api.repository;

import com.gencand.gencand_api.entity.TentativaLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;

public interface TentativaLoginRepository extends JpaRepository<TentativaLogin, String> {
    @Modifying
    @Query(value = """
        INSERT INTO tentativa_login (chave, tentativas, inicio_janela, bloqueado_ate)
        VALUES (:chave, 1, now(), null)
        ON CONFLICT (chave) DO UPDATE SET
            tentativas = CASE
                WHEN tentativa_login.inicio_janela <= now() - interval '15 minutes' THEN 1
                ELSE tentativa_login.tentativas + 1
            END,
            inicio_janela = CASE
                WHEN tentativa_login.inicio_janela <= now() - interval '15 minutes' THEN now()
                ELSE tentativa_login.inicio_janela
            END,
            bloqueado_ate = CASE
                WHEN tentativa_login.inicio_janela <= now() - interval '15 minutes' THEN null
                WHEN tentativa_login.tentativas + 1 >= :limite THEN now() + interval '15 minutes'
                ELSE tentativa_login.bloqueado_ate
            END
        """, nativeQuery = true)
    void registrarFalha(@Param("chave") String chave, @Param("limite") int limite);

    @Modifying
    @Query("delete from TentativaLogin t where t.chave in :chaves")
    void limpar(@Param("chaves") Collection<String> chaves);

    @Modifying
    @Query("delete from TentativaLogin t where t.inicioJanela < :limite and (t.bloqueadoAte is null or t.bloqueadoAte < :agora)")
    int excluirAntigas(@Param("limite") Instant limite, @Param("agora") Instant agora);
}
