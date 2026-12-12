package com.gencand.gencand_api.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "token_usuario")
public class TokenUsuario {
    @Id @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 30)
    private TipoTokenUsuario tipo;
    @Column(name = "token_hash", nullable = false, unique = true, length = 128)
    private String tokenHash;
    @Column(name = "expira_em", nullable = false)
    private Instant expiraEm;
    @Column(name = "usado", nullable = false)
    private boolean usado;
    @Column(name = "ip_origem", length = 64)
    private String ipOrigem;
    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected TokenUsuario() {}

    public TokenUsuario(Usuario usuario, TipoTokenUsuario tipo, String tokenHash,
                        Instant expiraEm, String ipOrigem, Instant criadoEm) {
        this.usuario = usuario;
        this.tipo = tipo;
        this.tokenHash = tokenHash;
        this.expiraEm = expiraEm;
        this.ipOrigem = ipOrigem;
        this.criadoEm = criadoEm;
        this.usado = false;
    }

    public UUID getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public TipoTokenUsuario getTipo() { return tipo; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpiraEm() { return expiraEm; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}
