package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "usuario")
public class Usuario {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "nome", length = 120)
    private String nome;
    @Column(name = "email", nullable = false, length = 254)
    private String email;
    @Column(name = "email_pendente", length = 254)
    private String emailPendente;
    @Column(name = "senha_hash", nullable = false, length = 100)
    private String senhaHash;
    @Column(name = "email_confirmado", nullable = false)
    private boolean emailConfirmado = false;
    @Column(name = "versao_token", nullable = false)
    private int versaoToken = 0;
    @Column(name = "periodo_padrao", nullable = false, length = 20)
    private String periodoPadrao = "SEMESTRE";
    @Column(name = "dias_para_parada", nullable = false)
    private int diasParaParada = 7;
    @Column(name = "freq_email", nullable = false, length = 20)
    private String freqEmail = "SEMANAL";
    @Column(name = "freq_celular", nullable = false, length = 20)
    private String freqCelular = "DIARIA";
    @Column(name = "dia_semana_resumo", nullable = false, length = 20)
    private String diaSemanaResumo = "SEGUNDA";
    @Column(name = "lembretes_entrevista_padrao", nullable = false, length = 500)
    private String lembretesEntrevistaPadrao = "1440";

    protected Usuario() {}
    public Usuario(String email, String senhaHash) { this(null, email, senhaHash); }
    public Usuario(String nome, String email, String senhaHash) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
    }
    public UUID getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String v) { nome = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { email = v; }
    public String getEmailPendente() { return emailPendente; }
    public void setEmailPendente(String v) { emailPendente = v; }
    public String getSenhaHash() { return senhaHash; }
    public void setSenhaHash(String v) { senhaHash = v; }
    public boolean isEmailConfirmado() { return emailConfirmado; }
    public void setEmailConfirmado(boolean v) { emailConfirmado = v; }
    public int getVersaoToken() { return versaoToken; }
    public void incrementarVersaoToken() { versaoToken++; }
    public String getPeriodoPadrao() { return periodoPadrao; }
    public void setPeriodoPadrao(String v) { periodoPadrao = v; }
    public int getDiasParaParada() { return diasParaParada; }
    public void setDiasParaParada(int v) { diasParaParada = v; }
    public String getFreqEmail() { return freqEmail; }
    public void setFreqEmail(String v) { freqEmail = v; }
    public String getFreqCelular() { return freqCelular; }
    public void setFreqCelular(String v) { freqCelular = v; }
    public String getDiaSemanaResumo() { return diaSemanaResumo; }
    public void setDiaSemanaResumo(String v) { diaSemanaResumo = v; }

    public List<Integer> getLembretesEntrevistaPadrao() {
        if (lembretesEntrevistaPadrao == null || lembretesEntrevistaPadrao.isBlank()) return List.of();
        return Arrays.stream(lembretesEntrevistaPadrao.split(","))
            .map(String::trim).filter(s -> !s.isEmpty()).map(Integer::parseInt).distinct().toList();
    }

    public void setLembretesEntrevistaPadrao(List<Integer> minutos) {
        lembretesEntrevistaPadrao = minutos.stream().distinct().sorted()
            .map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
    }
}
