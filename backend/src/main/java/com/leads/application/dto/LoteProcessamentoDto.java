package com.leads.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record LoteProcessamentoDto(
        UUID id,
        UUID loteId,
        int totalLinhas,
        int sucesso,
        int erro,
        long tempoMs,
        String status,
        double percentualConcluido,
        LocalDateTime updatedAt
) {
}
