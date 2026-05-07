package com.leads.application.dto;

import java.time.LocalDate;

public record LeadDto(
        String nome,
        String email,
        String telefone,
        String origem,
        LocalDate dataCadastro,
        int lineNumber
) {
}
