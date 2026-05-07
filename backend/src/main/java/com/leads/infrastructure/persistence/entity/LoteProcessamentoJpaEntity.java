package com.leads.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "lote_processamento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoteProcessamentoJpaEntity {

    @Id
    private UUID id;

    @Column(name = "lote_id", nullable = false, unique = true)
    private UUID loteId;

    @Column(name = "total_linhas", nullable = false)
    private int totalLinhas;

    @Column(nullable = false)
    private int sucesso;

    @Column(nullable = false)
    private int erro;

    @Column(name = "tempo_ms", nullable = false)
    private long tempoMs;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
