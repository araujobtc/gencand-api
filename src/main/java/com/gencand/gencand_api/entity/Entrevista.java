package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "entrevista")
public class Entrevista {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidatura_id", nullable = false)
    private Candidatura candidatura;
    @Column(name = "tipo", nullable = false, length = 80)
    private String tipo;
    @Column(name = "tipo_detalhe", length = 120)
    private String tipoDetalhe;
    @Column(name = "data_hora", nullable = false)
    private Instant dataHora;
    @Column(name = "plataforma_chamada", length = 120)
    private String plataformaChamada;
    @Column(name = "plataforma_detalhe", length = 120)
    private String plataformaDetalhe;
    @Column(name = "link_chamada")
    private String linkChamada;
    @Column(name = "endereco")
    private String endereco;

    protected Entrevista() {}
    public UUID getId() { return id; }
    public Candidatura getCandidatura() { return candidatura; }
    public void setCandidatura(Candidatura candidatura) { this.candidatura = candidatura; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getTipoDetalhe() { return tipoDetalhe; }
    public void setTipoDetalhe(String tipoDetalhe) { this.tipoDetalhe = tipoDetalhe; }
    public Instant getDataHora() { return dataHora; }
    public void setDataHora(Instant dataHora) { this.dataHora = dataHora; }
    public String getPlataformaChamada() { return plataformaChamada; }
    public void setPlataformaChamada(String plataformaChamada) { this.plataformaChamada = plataformaChamada; }
    public String getPlataformaDetalhe() { return plataformaDetalhe; }
    public void setPlataformaDetalhe(String plataformaDetalhe) { this.plataformaDetalhe = plataformaDetalhe; }
    public String getLinkChamada() { return linkChamada; }
    public void setLinkChamada(String linkChamada) { this.linkChamada = linkChamada; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
}
