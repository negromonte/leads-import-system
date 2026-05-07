package com.leads.domain.repository;

import com.leads.domain.model.Lote;

import java.util.Optional;
import java.util.UUID;

public interface LoteRepository {

    Lote save(Lote lote);

    Optional<Lote> findById(UUID id);

    long count();

    long countByStatus(String status);
}
