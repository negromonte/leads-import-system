package com.leads.domain.repository;

import com.leads.domain.model.Lead;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeadRepository {

    Lead save(Lead lead);

    List<Lead> saveAll(List<Lead> leads);

    Optional<Lead> findById(UUID id);

    Optional<Lead> findByEmail(String email);

    List<Lead> findByEmailIn(List<String> emails);

    Page<Lead> findWithFilters(String nome, String email, String origem, Pageable pageable);

    long count();
}
