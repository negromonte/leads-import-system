package com.leads.infrastructure.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leads.domain.model.LoteProcessamento;
import com.leads.domain.repository.LoteProcessamentoRepository;
import com.leads.infrastructure.web.SseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class LoteEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(LoteEventConsumer.class);

    private final LoteProcessamentoRepository loteProcessamentoRepository;
    private final ObjectMapper objectMapper;
    private final SseService sseService;

    public LoteEventConsumer(LoteProcessamentoRepository loteProcessamentoRepository,
                             ObjectMapper objectMapper,
                             SseService sseService) {
        this.loteProcessamentoRepository = loteProcessamentoRepository;
        this.objectMapper = objectMapper;
        this.sseService = sseService;
    }

    @KafkaListener(topics = "lote.chunk.concluido", groupId = "leads-processor")
    public void onChunkConcluido(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            UUID loteId = UUID.fromString(node.get("loteId").asText());
            int sucesso = node.get("sucesso").asInt();
            int erro = node.get("erro").asInt();
            int totalProcessado = node.get("totalProcessado").asInt();

            updateProcessamento(loteId, sucesso, erro);
            sseService.sendUpdate(loteId, message);

            log.info("Chunk concluído para lote {}: processados={}", loteId, totalProcessado);
        } catch (Exception e) {
            log.error("Erro ao processar evento lote.chunk.concluido: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "lote.finalizado", groupId = "leads-processor")
    public void onLoteFinalizado(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            UUID loteId = UUID.fromString(node.get("loteId").asText());

            sseService.sendUpdate(loteId, message);
            sseService.completeEmitter(loteId);

            log.info("Lote {} finalizado", loteId);
        } catch (Exception e) {
            log.error("Erro ao processar evento lote.finalizado: {}", e.getMessage(), e);
        }
    }

    @KafkaListener(topics = "lote.iniciado", groupId = "leads-processor")
    public void onLoteIniciado(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            UUID loteId = UUID.fromString(node.get("loteId").asText());

            sseService.sendUpdate(loteId, message);

            log.info("Lote {} iniciado", loteId);
        } catch (Exception e) {
            log.error("Erro ao processar evento lote.iniciado: {}", e.getMessage(), e);
        }
    }

    private void updateProcessamento(UUID loteId, int sucesso, int erro) {
        loteProcessamentoRepository.findByLoteId(loteId).ifPresent(proc -> {
            proc.setSucesso(proc.getSucesso() + sucesso);
            proc.setErro(proc.getErro() + erro);
            proc.setUpdatedAt(LocalDateTime.now());
            loteProcessamentoRepository.save(proc);
        });
    }
}
