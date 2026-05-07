package com.leads.domain.repository;

import com.leads.domain.model.LoteErro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface LoteErroRepository extends JpaRepository<LoteErro, UUID> {
    Page<LoteErro> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
