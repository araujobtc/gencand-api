package com.gencand.gencand_api.entity;
import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;
@Entity @Table(name="curriculo")
public class Curriculo {
 @Id @UuidGenerator(style=UuidGenerator.Style.VERSION_7) @Column(name="id",nullable=false,updatable=false) private UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @Column(name="nome",nullable=false,length=180) private String nome;
 @Column(name="principal",nullable=false) private boolean principal;
 @Column(name="arquivo",nullable=false,columnDefinition="bytea") private byte[] arquivo;
 protected Curriculo() {}
 public Curriculo(Usuario usuario,String nome,byte[] arquivo){this.usuario=usuario;this.nome=nome;this.arquivo=arquivo;}
 public UUID getId(){return id;} public Usuario getUsuario(){return usuario;} public String getNome(){return nome;}
 public boolean isPrincipal(){return principal;} public void setPrincipal(boolean v){principal=v;} public byte[] getArquivo(){return arquivo;}
}