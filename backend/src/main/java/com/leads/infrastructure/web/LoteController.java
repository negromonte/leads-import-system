package com.leads.infrastructure.web;

import com.leads.application.dto.LoteResponseDto;
import com.leads.application.usecase.UploadLoteUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/lotes")
public class LoteController {

    private final UploadLoteUseCase uploadLoteUseCase;

    public LoteController(UploadLoteUseCase uploadLoteUseCase) {
        this.uploadLoteUseCase = uploadLoteUseCase;
    }

    @PostMapping
    public ResponseEntity<LoteResponseDto> upload(@RequestParam("file") MultipartFile file) {
        LoteResponseDto response = uploadLoteUseCase.execute(file);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
