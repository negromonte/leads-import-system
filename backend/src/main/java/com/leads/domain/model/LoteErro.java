package com.leads.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lote_erros")
public class LoteErro {

    @Id
    private UUID id;

    @Column(name = "lote_id", nullable = false)
    private UUID loteId;

    @Column(name = "linha", nullable = false)
    private int linha;

    @Column(name = "email")
    private String email;

    @Column(name = "motivo", nullable = false)
    private String motivo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public LoteErro() {}

    public LoteErro(UUID loteId, int linha, String email, String motivo) {
        this.id = UUID.randomUUID();
        this.loteId = loteId;
        this.linha = linha;
        this.email = email;
        this.motivo = motivo;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getLoteId() { return loteId; }
    public void setLoteId(UUID loteId) { this.loteId = loteId; }

    public int getLinha() { return linha; }
    public void setLinha(int linha) { this.linha = linha; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
