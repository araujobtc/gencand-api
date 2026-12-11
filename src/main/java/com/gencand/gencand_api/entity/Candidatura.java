package com.gencand.gencand_api.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
@Entity @Table(name="candidatura")
public class Candidatura {
 @Id @UuidGenerator(style=UuidGenerator.Style.VERSION_7) @Column(name="id",nullable=false,updatable=false) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="plataforma_id") private Plataforma plataforma;
 @Column(name="titulo",nullable=false) private String titulo;
 @Column(name="empresa",nullable=false) private String empresa;
 @Column(name="link") private String link;
 @Column(name="data_candidatura",nullable=false) private LocalDate dataCandidatura=LocalDate.now(ZoneId.of("America/Sao_Paulo"));
 @Column(name="data_atualizacao",nullable=false) private Instant dataAtualizacao=Instant.now();
 @Column(name="status") private String status;
 @Column(name="etapa_reprovacao") private String etapaReprovacao;
 @Column(name="observacao") private String observacao;
 @Column(name="oculta",nullable=false) private boolean oculta=false;
 protected Candidatura(){}
 public UUID getId(){return id;}
 public Usuario getUsuario(){return usuario;} public void setUsuario(Usuario v){usuario=v;}
 public Plataforma getPlataforma(){return plataforma;} public void setPlataforma(Plataforma v){plataforma=v;}
 public String getTitulo(){return titulo;} public void setTitulo(String v){titulo=v;}
 public String getEmpresa(){return empresa;} public void setEmpresa(String v){empresa=v;}
 public String getLink(){return link;} public void setLink(String v){link=v;}
 public LocalDate getDataCandidatura(){return dataCandidatura;} public void setDataCandidatura(LocalDate v){dataCandidatura=v;}
 public Instant getDataAtualizacao(){return dataAtualizacao;} public void setDataAtualizacao(Instant v){dataAtualizacao=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getEtapaReprovacao(){return etapaReprovacao;} public void setEtapaReprovacao(String v){etapaReprovacao=v;}
 public String getObservacao(){return observacao;} public void setObservacao(String v){observacao=v;}
 public boolean isOculta(){return oculta;} public void setOculta(boolean v){oculta=v;}
}