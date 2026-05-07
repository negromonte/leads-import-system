package com.leads.application.usecase;

import com.leads.application.dto.ChunkResultDto;
import com.leads.application.dto.LeadDto;
import com.leads.domain.model.Lote;
import com.leads.domain.model.LoteProcessamento;
import com.leads.domain.model.LoteStatus;
import com.leads.domain.repository.LoteProcessamentoRepository;
import com.leads.domain.repository.LoteRepository;
import com.leads.infrastructure.messaging.LoteEventProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LoteProcessamentoService {

    private static final Logger log = LoggerFactory.getLogger(LoteProcessamentoService.class);

    private final ChunkProcessorService chunkProcessorService;
    private final LoteRepository loteRepository;
    private final LoteProcessamentoRepository loteProcessamentoRepository;
    private final LoteEventProducer loteEventProducer;
    private final int chunkSize;

    public LoteProcessamentoService(ChunkProcessorService chunkProcessorService,
                                    LoteRepository loteRepository,
                                    LoteProcessamentoRepository loteProcessamentoRepository,
                                    LoteEventProducer loteEventProducer,
                                    @Value("${csv.chunk.size:5000}") int chunkSize) {
        this.chunkProcessorService = chunkProcessorService;
        this.loteRepository = loteRepository;
        this.loteProcessamentoRepository = loteProcessamentoRepository;
        this.loteEventProducer = loteEventProducer;
        this.chunkSize = chunkSize;
    }

    @Async("taskExecutor")
    public void processarAsync(UUID loteId, List<LeadDto> leads) {
        long startTime = System.currentTimeMillis();
        int totalLinhas = leads.size();

        updateLoteStatus(loteId, LoteStatus.PROCESSANDO);
        loteEventProducer.publicarIniciado(loteId, getFileName(loteId), totalLinhas);

        try {
            processChunks(loteId, leads, totalLinhas, startTime);
        } catch (Exception e) {
            handleProcessingError(loteId, e);
        }
    }

    private void processChunks(UUID loteId, List<LeadDto> leads, int totalLinhas, long startTime) {
        List<List<LeadDto>> chunks = partitionList(leads, chunkSize);
        AtomicInteger totalSucesso = new AtomicInteger(0);
        AtomicInteger totalErro = new AtomicInteger(0);
        AtomicInteger totalProcessado = new AtomicInteger(0);

        List<CompletableFuture<ChunkResultDto>> futures = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            final int chunkIndex = i;
            final List<LeadDto> chunk = chunks.get(i);

            CompletableFuture<ChunkResultDto> future = CompletableFuture
                    .supplyAsync(() -> chunkProcessorService.processChunk(chunk, loteId, chunkIndex))
                    .thenApply(result -> {
                        int sucesso = totalSucesso.addAndGet(result.sucesso());
                        int erro = totalErro.addAndGet(result.erro());
                        int processado = totalProcessado.addAndGet(result.sucesso() + result.erro());

                        // Publish chunk event with cumulative totals
                        loteEventProducer.publicarChunkConcluido(
                                loteId, result.chunkIndex(),
                                sucesso, erro,
                                processado, totalLinhas
                        );

                        // Update processamento record in DB
                        updateProcessamentoProgress(loteId, sucesso, erro, processado);

                        log.debug("Lote {} chunk {}: processados={}/{}, sucesso={}, erro={}",
                                loteId, chunkIndex, processado, totalLinhas, sucesso, erro);
                        return result;
                    });
            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        long tempoMs = System.currentTimeMillis() - startTime;
        finalizeLoteProcessing(loteId, totalLinhas, totalSucesso.get(), totalErro.get(), tempoMs);
    }

    private void finalizeLoteProcessing(UUID loteId, int totalLinhas,
                                        int sucesso, int erro, long tempoMs) {
        updateLoteStatus(loteId, LoteStatus.CONCLUIDO);
        updateProcessamentoRecord(loteId, totalLinhas, sucesso, erro, tempoMs);
        loteEventProducer.publicarFinalizado(loteId, totalLinhas, sucesso, erro, tempoMs);
        log.info("Lote {} finalizado: {} sucesso, {} erros em {}ms",
                loteId, sucesso, erro, tempoMs);
    }

    private void handleProcessingError(UUID loteId, Exception e) {
        log.error("Erro ao processar lote {}: {}", loteId, e.getMessage(), e);
        updateLoteStatus(loteId, LoteStatus.ERRO);
    }

    private void updateLoteStatus(UUID loteId, LoteStatus status) {
        loteRepository.findById(loteId).ifPresent(lote -> {
            lote.setStatus(status);
            loteRepository.save(lote);
        });
    }

    private synchronized void updateProcessamentoProgress(UUID loteId, int sucesso, int erro, int processado) {
        loteProcessamentoRepository.findByLoteId(loteId).ifPresent(proc -> {
            proc.setSucesso(sucesso);
            proc.setErro(erro);
            proc.setUpdatedAt(LocalDateTime.now());
            loteProcessamentoRepository.save(proc);
        });
    }

    private void updateProcessamentoRecord(UUID loteId, int totalLinhas,
                                           int sucesso, int erro, long tempoMs) {
        loteProcessamentoRepository.findByLoteId(loteId).ifPresent(proc -> {
            proc.setTotalLinhas(totalLinhas);
            proc.setSucesso(sucesso);
            proc.setErro(erro);
            proc.setTempoMs(tempoMs);
            proc.setUpdatedAt(LocalDateTime.now());
            loteProcessamentoRepository.save(proc);
        });
    }

    private String getFileName(UUID loteId) {
        return loteRepository.findById(loteId)
                .map(Lote::getNomeArquivo)
                .orElse("desconhecido");
    }

    private <T> List<List<T>> partitionList(List<T> list, int size) {
        List<List<T>> partitions = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) {
            int end = Math.min(i + size, list.size());
            partitions.add(new ArrayList<>(list.subList(i, end)));
        }
        return partitions;
    }
}
