package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;

@Entity
@Table(name = "plataforma")
public class Plataforma {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Column(name = "nome", nullable = false, length = 120)
    private String nome;
    @Column(name = "dominio")
    private String dominio;
    @Column(name = "link", length = 2048)
    private String link;
    @Column(name = "observacao")
    private String observacao;
    @Column(name = "oculta", nullable = false)
    private boolean oculta = false;

    public Plataforma() {}
    public UUID getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDominio() { return dominio; }
    public void setDominio(String dominio) { this.dominio = dominio; }
    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public boolean isOculta() { return oculta; }
    public void setOculta(boolean oculta) { this.oculta = oculta; }
}
