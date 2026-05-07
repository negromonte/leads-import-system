package com.leads.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Lote {

    private UUID id;
    private String nomeArquivo;
    private LoteStatus status;
    private int totalLinhas;
    private LocalDateTime createdAt;

    public Lote() {
    }

    public Lote(UUID id, String nomeArquivo, LoteStatus status,
                int totalLinhas, LocalDateTime createdAt) {
        this.id = id;
        this.nomeArquivo = nomeArquivo;
        this.status = status;
        this.totalLinhas = totalLinhas;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNomeArquivo() {
        return nomeArquivo;
    }

    public void setNomeArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public LoteStatus getStatus() {
        return status;
    }

    public void setStatus(LoteStatus status) {
        this.status = status;
    }

    public int getTotalLinhas() {
        return totalLinhas;
    }

    public void setTotalLinhas(int totalLinhas) {
        this.totalLinhas = totalLinhas;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
