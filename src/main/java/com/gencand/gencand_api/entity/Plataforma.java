package com.gencand.gencand_api.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;
@Entity @Table(name="plataforma")
public class Plataforma {
 @Id @UuidGenerator(style=UuidGenerator.Style.VERSION_7) @Column(name="id",nullable=false,updatable=false) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @Column(name="nome",nullable=false,length=120) private String nome;
 @Column(name="dominio") private String dominio;
 @Column(name="observacao") private String observacao;
 @Column(name="oculta",nullable=false) private boolean oculta=false;
 protected Plataforma(){}
 public UUID getId(){return id;}
 public Usuario getUsuario(){return usuario;} public void setUsuario(Usuario v){usuario=v;}
 public String getNome(){return nome;} public void setNome(String v){nome=v;}
 public String getDominio(){return dominio;} public void setDominio(String v){dominio=v;}
 public String getObservacao(){return observacao;} public void setObservacao(String v){observacao=v;}
 public boolean isOculta(){return oculta;} public void setOculta(boolean v){oculta=v;}
}