package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;

@Entity
@Table(name = "lembrete_entrevista")
public class LembreteEntrevista {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entrevista_id", nullable = false)
    private Entrevista entrevista;
    @Column(name = "minutos_antes", nullable = false)
    private int minutosAntes;
    @Column(name = "enviado", nullable = false)
    private boolean enviado = false;

    protected LembreteEntrevista() {}
    public LembreteEntrevista(Entrevista entrevista, int minutosAntes) {
        this.entrevista = entrevista;
        this.minutosAntes = minutosAntes;
    }
    public UUID getId() { return id; }
    public Entrevista getEntrevista() { return entrevista; }
    public int getMinutosAntes() { return minutosAntes; }
    public boolean isEnviado() { return enviado; }
    public void setEnviado(boolean enviado) { this.enviado = enviado; }
}
