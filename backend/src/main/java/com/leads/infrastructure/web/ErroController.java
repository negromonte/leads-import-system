package com.leads.infrastructure.web;

import com.leads.application.dto.ErroDetalheDto;
import com.leads.application.usecase.BuscarErrosUseCase;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/erros")
public class ErroController {

    private final BuscarErrosUseCase buscarErrosUseCase;

    public ErroController(BuscarErrosUseCase buscarErrosUseCase) {
        this.buscarErrosUseCase = buscarErrosUseCase;
    }

    @GetMapping
    public ResponseEntity<Page<ErroDetalheDto>> getErros(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(buscarErrosUseCase.execute(page, size));
    }
}
