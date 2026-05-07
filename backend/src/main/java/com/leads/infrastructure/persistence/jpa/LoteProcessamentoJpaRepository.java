package com.leads.infrastructure.persistence.jpa;

import com.leads.infrastructure.persistence.entity.LoteProcessamentoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoteProcessamentoJpaRepository extends JpaRepository<LoteProcessamentoJpaEntity, UUID> {

    Optional<LoteProcessamentoJpaEntity> findByLoteId(UUID loteId);

    @Query("SELECT COALESCE(AVG(CASE WHEN lp.totalLinhas > 0 THEN (lp.erro * 100.0 / lp.totalLinhas) ELSE 0 END), 0) FROM LoteProcessamentoJpaEntity lp")
    double averageErrorRate();
}
