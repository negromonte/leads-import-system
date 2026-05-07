package com.leads.infrastructure.persistence.impl;

import com.leads.domain.model.Lead;
import com.leads.domain.repository.LeadRepository;
import com.leads.infrastructure.persistence.entity.LeadJpaEntity;
import com.leads.infrastructure.persistence.jpa.LeadJpaRepository;
import com.leads.infrastructure.persistence.mapper.LeadMapper;
import com.leads.infrastructure.persistence.spec.LeadSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class LeadRepositoryImpl implements LeadRepository {

    private final LeadJpaRepository jpaRepository;
    private final LeadMapper mapper;

    public LeadRepositoryImpl(LeadJpaRepository jpaRepository, LeadMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Lead save(Lead lead) {
        LeadJpaEntity entity = mapper.toEntity(lead);
        LeadJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<Lead> saveAll(List<Lead> leads) {
        List<LeadJpaEntity> entities = mapper.toEntityList(leads);
        List<LeadJpaEntity> saved = jpaRepository.saveAll(entities);
        return mapper.toDomainList(saved);
    }

    @Override
    public Optional<Lead> findById(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Lead> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public List<Lead> findByEmailIn(List<String> emails) {
        return mapper.toDomainList(jpaRepository.findByEmailIn(emails));
    }

    @Override
    public Page<Lead> findWithFilters(String nome, String email, String origem, Pageable pageable) {
        Specification<LeadJpaEntity> spec = LeadSpecification.withFilters(nome, email, origem);
        return jpaRepository.findAll(spec, pageable).map(mapper::toDomain);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
}
