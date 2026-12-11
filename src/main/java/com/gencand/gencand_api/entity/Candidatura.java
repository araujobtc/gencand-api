package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "candidatura")
public class Candidatura {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plataforma_id")
    private Plataforma plataforma;
    @Column(name = "titulo", nullable = false)
    private String titulo;
    @Column(name = "empresa", nullable = false)
    private String empresa;
    @Column(name = "link")
    private String link;
    @Column(name = "data_candidatura", nullable = false)
    private LocalDate dataCandidatura = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
    @Column(name = "data_atualizacao", nullable = false)
    private Instant dataAtualizacao = Instant.now();
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 40)
    private StatusCandidatura status;
    @Column(name = "etapa_reprovacao")
    private String etapaReprovacao;
    @Column(name = "observacao")
    private String observacao;
    @Column(name = "oculta", nullable = false)
    private boolean oculta = false;

    public Candidatura() {}
    public UUID getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Plataforma getPlataforma() { return plataforma; }
    public void setPlataforma(Plataforma plataforma) { this.plataforma = plataforma; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public LocalDate getDataCandidatura() { return dataCandidatura; }
    public void setDataCandidatura(LocalDate dataCandidatura) { this.dataCandidatura = dataCandidatura; }
    public Instant getDataAtualizacao() { return dataAtualizacao; }
    public void setDataAtualizacao(Instant dataAtualizacao) { this.dataAtualizacao = dataAtualizacao; }
    public StatusCandidatura getStatus() { return status; }
    public void setStatus(StatusCandidatura status) { this.status = status; }
    public String getEtapaReprovacao() { return etapaReprovacao; }
    public void setEtapaReprovacao(String etapaReprovacao) { this.etapaReprovacao = etapaReprovacao; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public boolean isOculta() { return oculta; }
    public void setOculta(boolean oculta) { this.oculta = oculta; }
}
