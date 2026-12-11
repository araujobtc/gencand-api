package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "historico_status")
public class HistoricoStatus {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidatura_id", nullable = false)
    private Candidatura candidatura;
    @Column(name = "status_anterior", length = 40)
    private String statusAnterior;
    @Column(name = "status_novo", nullable = false, length = 40)
    private String statusNovo;
    @Column(name = "alterado_em", nullable = false)
    private Instant alteradoEm = Instant.now();

    protected HistoricoStatus() {}
    public HistoricoStatus(Candidatura candidatura, String statusAnterior, String statusNovo, Instant alteradoEm) {
        this.candidatura = candidatura;
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.alteradoEm = alteradoEm;
    }
    public UUID getId() { return id; }
    public String getStatusAnterior() { return statusAnterior; }
    public String getStatusNovo() { return statusNovo; }
    public Instant getAlteradoEm() { return alteradoEm; }
}
