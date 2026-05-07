package com.leads.infrastructure.persistence.impl;

import com.leads.domain.model.Lote;
import com.leads.domain.repository.LoteRepository;
import com.leads.infrastructure.persistence.entity.LoteJpaEntity;
import com.leads.infrastructure.persistence.jpa.LoteJpaRepository;
import com.leads.infrastructure.persistence.mapper.LoteMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class LoteRepositoryImpl implements LoteRepository {

    private final LoteJpaRepository jpaRepository;
    private final LoteMapper mapper;

    public LoteRepositoryImpl(LoteJpaRepository jpaRepository, LoteMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Lote save(Lote lote) {
        LoteJpaEntity entity = mapper.toEntity(lote);
        LoteJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Lote> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }

    @Override
    public long countByStatus(String status) {
        return jpaRepository.countByStatus(status);
    }
}
