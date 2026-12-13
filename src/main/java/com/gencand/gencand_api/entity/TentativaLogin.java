package com.gencand.gencand_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tentativa_login")
public class TentativaLogin {
    @Id
    @Column(name = "chave", length = 64, nullable = false)
    private String chave;

    @Column(name = "tentativas", nullable = false)
    private int tentativas;

    @Column(name = "inicio_janela", nullable = false)
    private Instant inicioJanela;

    @Column(name = "bloqueado_ate")
    private Instant bloqueadoAte;

    protected TentativaLogin() {}

    public String getChave() { return chave; }
    public int getTentativas() { return tentativas; }
    public Instant getInicioJanela() { return inicioJanela; }
    public Instant getBloqueadoAte() { return bloqueadoAte; }
}