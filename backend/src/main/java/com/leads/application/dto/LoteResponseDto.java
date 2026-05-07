package com.leads.application.dto;

import java.util.UUID;

public record LoteResponseDto(
        UUID loteId,
        String nomeArquivo,
        String status,
        int totalLinhas
) {
}
