package com.leads.application.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record ErroDetalheDto(
        UUID id,
        UUID loteId,
        String nomeArquivo,
        int linha,
        String email,
        String motivo,
        LocalDateTime createdAt
) {
}
