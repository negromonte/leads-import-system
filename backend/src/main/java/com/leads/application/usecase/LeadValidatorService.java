package com.leads.application.usecase;

import com.leads.application.dto.LeadDto;
import com.leads.domain.exception.LeadInvalidoException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class LeadValidatorService {

    public record InvalidLead(LeadDto lead, String motivo) {}
    public record ValidationResult(List<LeadDto> validLeads, List<InvalidLead> invalidLeads) {}

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final int NOME_MAX_LENGTH = 255;
    private static final int EMAIL_MAX_LENGTH = 255;
    private static final int TELEFONE_MAX_LENGTH = 20;

    public ValidationResult validate(List<LeadDto> leads) {
        List<LeadDto> validLeads = new ArrayList<>();
        List<InvalidLead> invalidLeads = new ArrayList<>();

        for (LeadDto lead : leads) {
            String erro = getValidationError(lead);
            if (erro == null) {
                validLeads.add(lead);
            } else {
                invalidLeads.add(new InvalidLead(lead, erro));
            }
        }
        return new ValidationResult(validLeads, invalidLeads);
    }

    private String getValidationError(LeadDto lead) {
        if (!hasValidNome(lead.nome())) return "Nome inválido ou ausente";
        if (!hasValidEmail(lead.email())) return "E-mail inválido ou ausente";
        if (!hasValidTelefone(lead.telefone())) return "Telefone inválido";
        if (!hasValidOrigem(lead.origem())) return "Origem excede o tamanho máximo";
        return null;
    }

    private boolean hasValidNome(String nome) {
        return nome != null && !nome.isBlank() && nome.length() <= NOME_MAX_LENGTH;
    }

    private boolean hasValidEmail(String email) {
        if (email == null || email.isBlank() || email.length() > EMAIL_MAX_LENGTH) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean hasValidTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            return true;
        }
        return telefone.length() <= TELEFONE_MAX_LENGTH;
    }

    private boolean hasValidOrigem(String origem) {
        if (origem == null || origem.isBlank()) {
            return true;
        }
        return origem.length() <= 100;
    }
}
