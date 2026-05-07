package com.leads.infrastructure.persistence.jpa;

import com.leads.infrastructure.persistence.entity.LoteJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoteJpaRepository extends JpaRepository<LoteJpaEntity, UUID> {

    long countByStatus(String status);
}
