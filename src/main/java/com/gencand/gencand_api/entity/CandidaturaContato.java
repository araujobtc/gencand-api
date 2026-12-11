package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;

@Entity
@Table(name = "candidatura_contato",
    uniqueConstraints = @UniqueConstraint(name = "ux_candidatura_contato", columnNames = {"candidatura_id", "contato_id"}))
public class CandidaturaContato {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidatura_id", nullable = false)
    private Candidatura candidatura;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contato_id", nullable = false)
    private Contato contato;
    @Column(name = "observacao")
    private String observacao;

    protected CandidaturaContato() {}
    public CandidaturaContato(Candidatura candidatura, Contato contato, String observacao) {
        this.candidatura = candidatura;
        this.contato = contato;
        this.observacao = observacao;
    }
    public UUID getId() { return id; }
    public Candidatura getCandidatura() { return candidatura; }
    public Contato getContato() { return contato; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}
