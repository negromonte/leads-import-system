package com.leads.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record LeadResponseDto(
        UUID id,
        String nome,
        String email,
        String telefone,
        String origem,
        LocalDate dataCadastro,
        UUID loteId,
        LocalDateTime createdAt
) {
}
