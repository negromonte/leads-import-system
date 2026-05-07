package com.leads.infrastructure.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {

    private static final Logger log = LoggerFactory.getLogger(SseService.class);
    private static final long SSE_TIMEOUT_MS = 600_000L;

    private final Map<UUID, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter createEmitter(UUID loteId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);

        emitter.onCompletion(() -> removeEmitter(loteId));
        emitter.onTimeout(() -> removeEmitter(loteId));
        emitter.onError(e -> removeEmitter(loteId));

        emitters.put(loteId, emitter);
        return emitter;
    }

    public void sendUpdate(UUID loteId, String data) {
        SseEmitter emitter = emitters.get(loteId);
        if (emitter == null) {
            return;
        }
        try {
            emitter.send(SseEmitter.event()
                    .name("lote-update")
                    .data(data));
        } catch (IOException e) {
            log.warn("Erro ao enviar SSE para lote {}: {}", loteId, e.getMessage());
            removeEmitter(loteId);
        }
    }

    public void completeEmitter(UUID loteId) {
        SseEmitter emitter = emitters.get(loteId);
        if (emitter != null) {
            try {
                emitter.complete();
            } catch (Exception e) {
                log.warn("Erro ao completar SSE para lote {}: {}", loteId, e.getMessage());
            }
            removeEmitter(loteId);
        }
    }

    private void removeEmitter(UUID loteId) {
        emitters.remove(loteId);
        log.debug("SSE emitter removido para lote {}", loteId);
    }
}
