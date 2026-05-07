package com.leads.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class LoteProcessamento {

    private UUID id;
    private UUID loteId;
    private int totalLinhas;
    private int sucesso;
    private int erro;
    private long tempoMs;
    private LocalDateTime updatedAt;

    public LoteProcessamento() {
    }

    public LoteProcessamento(UUID id, UUID loteId, int totalLinhas,
                             int sucesso, int erro, long tempoMs,
                             LocalDateTime updatedAt) {
        this.id = id;
        this.loteId = loteId;
        this.totalLinhas = totalLinhas;
        this.sucesso = sucesso;
        this.erro = erro;
        this.tempoMs = tempoMs;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getLoteId() {
        return loteId;
    }

    public void setLoteId(UUID loteId) {
        this.loteId = loteId;
    }

    public int getTotalLinhas() {
        return totalLinhas;
    }

    public void setTotalLinhas(int totalLinhas) {
        this.totalLinhas = totalLinhas;
    }

    public int getSucesso() {
        return sucesso;
    }

    public void setSucesso(int sucesso) {
        this.sucesso = sucesso;
    }

    public int getErro() {
        return erro;
    }

    public void setErro(int erro) {
        this.erro = erro;
    }

    public long getTempoMs() {
        return tempoMs;
    }

    public void setTempoMs(long tempoMs) {
        this.tempoMs = tempoMs;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
