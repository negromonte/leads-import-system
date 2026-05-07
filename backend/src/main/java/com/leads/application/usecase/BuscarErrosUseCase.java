package com.leads.application.usecase;

import com.leads.application.dto.ErroDetalheDto;
import com.leads.domain.model.Lote;
import com.leads.domain.model.LoteErro;
import com.leads.domain.repository.LoteErroRepository;
import com.leads.domain.repository.LoteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BuscarErrosUseCase {

    private final LoteErroRepository loteErroRepository;
    private final LoteRepository loteRepository;

    public BuscarErrosUseCase(LoteErroRepository loteErroRepository, LoteRepository loteRepository) {
        this.loteErroRepository = loteErroRepository;
        this.loteRepository = loteRepository;
    }

    public Page<ErroDetalheDto> execute(int page, int size) {
        Page<LoteErro> errosPage = loteErroRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
        return errosPage.map(erro -> {
            String nomeArquivo = loteRepository.findById(erro.getLoteId())
                    .map(Lote::getNomeArquivo)
                    .orElse("Desconhecido");
                    
            return new ErroDetalheDto(
                    erro.getId(),
                    erro.getLoteId(),
                    nomeArquivo,
                    erro.getLinha(),
                    erro.getEmail(),
                    erro.getMotivo(),
                    erro.getCreatedAt()
            );
        });
    }
}
