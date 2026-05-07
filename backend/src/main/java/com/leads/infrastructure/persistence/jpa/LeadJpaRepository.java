package com.leads.infrastructure.persistence.jpa;

import com.leads.infrastructure.persistence.entity.LeadJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LeadJpaRepository extends JpaRepository<LeadJpaEntity, UUID>,
                                           JpaSpecificationExecutor<LeadJpaEntity> {

    Optional<LeadJpaEntity> findByEmail(String email);

    List<LeadJpaEntity> findByEmailIn(List<String> emails);
}
