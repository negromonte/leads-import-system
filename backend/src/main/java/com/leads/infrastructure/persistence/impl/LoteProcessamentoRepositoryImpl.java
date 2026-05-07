package com.leads.infrastructure.persistence.impl;

import com.leads.domain.model.LoteProcessamento;
import com.leads.domain.repository.LoteProcessamentoRepository;
import com.leads.infrastructure.persistence.entity.LoteProcessamentoJpaEntity;
import com.leads.infrastructure.persistence.jpa.LoteProcessamentoJpaRepository;
import com.leads.infrastructure.persistence.mapper.LoteProcessamentoMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class LoteProcessamentoRepositoryImpl implements LoteProcessamentoRepository {

    private final LoteProcessamentoJpaRepository jpaRepository;
    private final LoteProcessamentoMapper mapper;

    public LoteProcessamentoRepositoryImpl(LoteProcessamentoJpaRepository jpaRepository,
                                           LoteProcessamentoMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public LoteProcessamento save(LoteProcessamento loteProcessamento) {
        LoteProcessamentoJpaEntity entity = mapper.toEntity(loteProcessamento);
        LoteProcessamentoJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<LoteProcessamento> findByLoteId(UUID loteId) {
        return jpaRepository.findByLoteId(loteId).map(mapper::toDomain);
    }

    @Override
    public double averageErrorRate() {
        return jpaRepository.averageErrorRate();
    }
}
