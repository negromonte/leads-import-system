package com.leads.application.usecase;

import com.leads.application.dto.ChunkResultDto;
import com.leads.application.dto.LeadDto;
import com.leads.domain.model.Lead;
import com.leads.domain.repository.LeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import com.leads.application.usecase.LeadValidatorService.ValidationResult;
import com.leads.domain.model.LoteErro;
import com.leads.domain.repository.LoteErroRepository;

@Service
public class ChunkProcessorService {

    private final LeadRepository leadRepository;
    private final LeadValidatorService leadValidatorService;
    private final LoteErroRepository loteErroRepository;

    public ChunkProcessorService(LeadRepository leadRepository,
                                 LeadValidatorService leadValidatorService,
                                 LoteErroRepository loteErroRepository) {
        this.leadRepository = leadRepository;
        this.leadValidatorService = leadValidatorService;
        this.loteErroRepository = loteErroRepository;
    }

    public ChunkResultDto processChunk(List<LeadDto> chunk, UUID loteId, int chunkIndex) {
        List<LoteErro> errosParaSalvar = new ArrayList<>();

        ValidationResult validationResult = leadValidatorService.validate(chunk);
        List<LeadDto> validLeads = validationResult.validLeads();
        
        validationResult.invalidLeads().forEach(invalid -> {
            errosParaSalvar.add(new LoteErro(loteId, invalid.lead().lineNumber(), invalid.lead().email(), invalid.motivo()));
        });

        List<LeadDto> deduplicatedLeads = deduplicateByEmail(validLeads, loteId, errosParaSalvar);
        List<LeadDto> newLeads = filterExistingEmails(deduplicatedLeads, loteId, errosParaSalvar);

        List<Lead> leadsToSave = mapToEntities(newLeads, loteId);
        
        int saveErrors = 0;
        if (!leadsToSave.isEmpty()) {
            try {
                leadRepository.saveAll(leadsToSave);
            } catch (Exception e) {
                for (Lead lead : leadsToSave) {
                    try {
                        leadRepository.save(lead);
                    } catch (Exception ex) {
                        saveErrors++;
                        // Find original line number
                        int linha = newLeads.stream()
                                .filter(dto -> dto.email().equalsIgnoreCase(lead.getEmail()))
                                .findFirst()
                                .map(LeadDto::lineNumber)
                                .orElse(0);
                        errosParaSalvar.add(new LoteErro(loteId, linha, lead.getEmail(), "Erro ao salvar no banco de dados (violação de dados)"));
                    }
                }
            }
        }

        if (!errosParaSalvar.isEmpty()) {
            loteErroRepository.saveAll(errosParaSalvar);
        }

        return new ChunkResultDto(newLeads.size() - saveErrors, errosParaSalvar.size(), chunkIndex);
    }

    private List<LeadDto> deduplicateByEmail(List<LeadDto> leads, UUID loteId, List<LoteErro> erros) {
        Map<String, LeadDto> uniqueMap = new java.util.LinkedHashMap<>();
        for (LeadDto lead : leads) {
            String key = lead.email().toLowerCase();
            if (uniqueMap.containsKey(key)) {
                erros.add(new LoteErro(loteId, lead.lineNumber(), lead.email(), "Duplicado no mesmo arquivo"));
            } else {
                uniqueMap.put(key, lead);
            }
        }
        return new ArrayList<>(uniqueMap.values());
    }

    private List<LeadDto> filterExistingEmails(List<LeadDto> leads, UUID loteId, List<LoteErro> erros) {
        List<String> emails = leads.stream()
                .map(LeadDto::email)
                .toList();

        List<Lead> existingLeads = leadRepository.findByEmailIn(emails);
        List<String> existingEmails = existingLeads.stream()
                .map(l -> l.getEmail().toLowerCase())
                .toList();

        List<LeadDto> newLeads = new ArrayList<>();
        for (LeadDto lead : leads) {
            if (existingEmails.contains(lead.email().toLowerCase())) {
                erros.add(new LoteErro(loteId, lead.lineNumber(), lead.email(), "E-mail já cadastrado"));
            } else {
                newLeads.add(lead);
            }
        }
        return newLeads;
    }

    private List<Lead> mapToEntities(List<LeadDto> dtos, UUID loteId) {
        return dtos.stream()
                .map(dto -> {
                    Lead lead = new Lead();
                    lead.setId(UUID.randomUUID());
                    lead.setNome(dto.nome());
                    lead.setEmail(dto.email());
                    lead.setTelefone(dto.telefone());
                    lead.setOrigem(dto.origem());
                    lead.setDataCadastro(dto.dataCadastro());
                    lead.setLoteId(loteId);
                    lead.setCreatedAt(LocalDateTime.now());
                    return lead;
                })
                .toList();
    }
}
