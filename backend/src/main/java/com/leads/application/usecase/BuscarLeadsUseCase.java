package com.leads.application.usecase;

import com.leads.application.dto.LeadResponseDto;
import com.leads.domain.model.Lead;
import com.leads.domain.repository.LeadRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class BuscarLeadsUseCase {

    private final LeadRepository leadRepository;

    public BuscarLeadsUseCase(LeadRepository leadRepository) {
        this.leadRepository = leadRepository;
    }

    public Page<LeadResponseDto> execute(String nome, String email,
                                         String origem, Pageable pageable) {
        Page<Lead> leads = leadRepository.findWithFilters(nome, email, origem, pageable);
        return leads.map(this::toResponseDto);
    }

    private LeadResponseDto toResponseDto(Lead lead) {
        return new LeadResponseDto(
                lead.getId(),
                lead.getNome(),
                lead.getEmail(),
                lead.getTelefone(),
                lead.getOrigem(),
                lead.getDataCadastro(),
                lead.getLoteId(),
                lead.getCreatedAt()
        );
    }
}
