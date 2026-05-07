package com.leads.application.usecase;

import com.leads.application.dto.LeadDto;
import com.leads.application.dto.LoteResponseDto;
import com.leads.domain.model.Lote;
import com.leads.domain.model.LoteProcessamento;
import com.leads.domain.model.LoteStatus;
import com.leads.domain.repository.LoteProcessamentoRepository;
import com.leads.domain.repository.LoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UploadLoteUseCase {

    private final CsvParserService csvParserService;
    private final LoteRepository loteRepository;
    private final LoteProcessamentoRepository loteProcessamentoRepository;
    private final LoteProcessamentoService loteProcessamentoService;

    public UploadLoteUseCase(CsvParserService csvParserService,
                             LoteRepository loteRepository,
                             LoteProcessamentoRepository loteProcessamentoRepository,
                             LoteProcessamentoService loteProcessamentoService) {
        this.csvParserService = csvParserService;
        this.loteRepository = loteRepository;
        this.loteProcessamentoRepository = loteProcessamentoRepository;
        this.loteProcessamentoService = loteProcessamentoService;
    }

    public LoteResponseDto execute(MultipartFile file) {
        List<LeadDto> parsedLeads = csvParserService.parse(file);
        Lote lote = createAndSaveLote(file.getOriginalFilename(), parsedLeads.size());
        createProcessamentoRecord(lote.getId(), parsedLeads.size());
        triggerAsyncProcessing(lote.getId(), parsedLeads);
        return buildResponse(lote);
    }

    private Lote createAndSaveLote(String filename, int totalLinhas) {
        Lote lote = new Lote();
        lote.setId(UUID.randomUUID());
        lote.setNomeArquivo(filename);
        lote.setStatus(LoteStatus.AGUARDANDO_PROCESSAMENTO);
        lote.setTotalLinhas(totalLinhas);
        lote.setCreatedAt(LocalDateTime.now());
        return loteRepository.save(lote);
    }

    private void createProcessamentoRecord(UUID loteId, int totalLinhas) {
        LoteProcessamento processamento = new LoteProcessamento();
        processamento.setId(UUID.randomUUID());
        processamento.setLoteId(loteId);
        processamento.setTotalLinhas(totalLinhas);
        processamento.setSucesso(0);
        processamento.setErro(0);
        processamento.setTempoMs(0);
        processamento.setUpdatedAt(LocalDateTime.now());
        loteProcessamentoRepository.save(processamento);
    }

    private void triggerAsyncProcessing(UUID loteId, List<LeadDto> leads) {
        loteProcessamentoService.processarAsync(loteId, leads);
    }

    private LoteResponseDto buildResponse(Lote lote) {
        return new LoteResponseDto(
                lote.getId(),
                lote.getNomeArquivo(),
                lote.getStatus().name(),
                lote.getTotalLinhas()
        );
    }
}
