package com.leads.infrastructure.web;

import com.leads.application.dto.LeadResponseDto;
import com.leads.application.usecase.BuscarLeadsUseCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final BuscarLeadsUseCase buscarLeadsUseCase;

    public LeadController(BuscarLeadsUseCase buscarLeadsUseCase) {
        this.buscarLeadsUseCase = buscarLeadsUseCase;
    }

    @GetMapping
    public ResponseEntity<Page<LeadResponseDto>> buscar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String origem,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<LeadResponseDto> result = buscarLeadsUseCase.execute(nome, email, origem, pageable);
        return ResponseEntity.ok(result);
    }
}
