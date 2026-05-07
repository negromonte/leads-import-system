package com.leads.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Lead {

    private UUID id;
    private String nome;
    private String email;
    private String telefone;
    private String origem;
    private LocalDate dataCadastro;
    private UUID loteId;
    private LocalDateTime createdAt;

    public Lead() {
    }

    public Lead(UUID id, String nome, String email, String telefone,
                String origem, LocalDate dataCadastro, UUID loteId,
                LocalDateTime createdAt) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.origem = origem;
        this.dataCadastro = dataCadastro;
        this.loteId = loteId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public UUID getLoteId() {
        return loteId;
    }

    public void setLoteId(UUID loteId) {
        this.loteId = loteId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
