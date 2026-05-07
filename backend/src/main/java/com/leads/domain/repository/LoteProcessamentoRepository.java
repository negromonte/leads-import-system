package com.leads.domain.repository;

import com.leads.domain.model.LoteProcessamento;

import java.util.Optional;
import java.util.UUID;

public interface LoteProcessamentoRepository {

    LoteProcessamento save(LoteProcessamento loteProcessamento);

    Optional<LoteProcessamento> findByLoteId(UUID loteId);

    double averageErrorRate();
}
