package com.leads.application.dto;

public record ChunkResultDto(
        int sucesso,
        int erro,
        int chunkIndex
) {
}
