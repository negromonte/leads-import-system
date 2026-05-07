package com.leads.infrastructure.web;

import com.leads.infrastructure.web.SseService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("/api/lotes")
public class LoteStatusController {

    private final SseService sseService;

    public LoteStatusController(SseService sseService) {
        this.sseService = sseService;
    }

    @GetMapping(value = "/{id}/status", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamLoteStatus(@PathVariable UUID id) {
        return sseService.createEmitter(id);
    }
}
