package com.leads.infrastructure.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class LoteEventProducer {

    private static final Logger log = LoggerFactory.getLogger(LoteEventProducer.class);

    private static final String TOPIC_LOTE_INICIADO = "lote.iniciado";
    private static final String TOPIC_CHUNK_CONCLUIDO = "lote.chunk.concluido";
    private static final String TOPIC_LOTE_FINALIZADO = "lote.finalizado";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public LoteEventProducer(KafkaTemplate<String, String> kafkaTemplate,
                             ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publicarIniciado(UUID loteId, String nomeArquivo, int totalLinhas) {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("loteId", loteId.toString());
        payload.put("nomeArquivo", nomeArquivo);
        payload.put("totalLinhas", totalLinhas);
        payload.put("status", "PROCESSANDO");
        payload.put("timestamp", Instant.now().toString());

        send(TOPIC_LOTE_INICIADO, loteId.toString(), payload);
    }

    public void publicarChunkConcluido(UUID loteId, int chunkIndex,
                                       int sucesso, int erro,
                                       int totalProcessado, int totalLinhas) {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("loteId", loteId.toString());
        payload.put("chunkIndex", chunkIndex);
        payload.put("sucesso", sucesso);
        payload.put("erro", erro);
        payload.put("totalProcessado", totalProcessado);
        payload.put("totalLinhas", totalLinhas);
        payload.put("status", "PROCESSANDO");
        payload.put("timestamp", Instant.now().toString());

        send(TOPIC_CHUNK_CONCLUIDO, loteId.toString(), payload);
    }

    public void publicarFinalizado(UUID loteId, int totalLinhas,
                                   int sucesso, int erro, long tempoMs) {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.put("loteId", loteId.toString());
        payload.put("totalLinhas", totalLinhas);
        payload.put("sucesso", sucesso);
        payload.put("erro", erro);
        payload.put("totalProcessado", totalLinhas);
        payload.put("tempoMs", tempoMs);
        payload.put("status", "CONCLUIDO");
        payload.put("timestamp", Instant.now().toString());

        send(TOPIC_LOTE_FINALIZADO, loteId.toString(), payload);
    }

    private void send(String topic, String key, ObjectNode payload) {
        try {
            String message = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(topic, key, message);
            log.info("Evento publicado no tópico {}: {}", topic, message);
        } catch (Exception e) {
            log.error("Erro ao publicar evento no tópico {}: {}", topic, e.getMessage(), e);
        }
    }
}
