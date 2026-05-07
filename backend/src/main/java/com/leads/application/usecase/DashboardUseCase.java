package com.leads.application.usecase;

import com.leads.application.dto.DashboardDto;
import com.leads.domain.model.LoteStatus;
import com.leads.domain.repository.LeadRepository;
import com.leads.domain.repository.LoteProcessamentoRepository;
import com.leads.domain.repository.LoteRepository;
import org.springframework.stereotype.Service;

@Service
public class DashboardUseCase {

    private final LeadRepository leadRepository;
    private final LoteRepository loteRepository;
    private final LoteProcessamentoRepository loteProcessamentoRepository;

    public DashboardUseCase(LeadRepository leadRepository,
                            LoteRepository loteRepository,
                            LoteProcessamentoRepository loteProcessamentoRepository) {
        this.leadRepository = leadRepository;
        this.loteRepository = loteRepository;
        this.loteProcessamentoRepository = loteProcessamentoRepository;
    }

    public DashboardDto execute() {
        long totalLeads = leadRepository.count();
        long totalLotes = loteRepository.count();
        long lotesProcessados = loteRepository.countByStatus(LoteStatus.CONCLUIDO.name());
        double taxaErroMedia = loteProcessamentoRepository.averageErrorRate();

        return new DashboardDto(totalLeads, totalLotes, lotesProcessados, taxaErroMedia);
    }
}
