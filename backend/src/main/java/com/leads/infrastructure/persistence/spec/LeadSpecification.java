package com.leads.infrastructure.persistence.spec;

import com.leads.infrastructure.persistence.entity.LeadJpaEntity;
import org.springframework.data.jpa.domain.Specification;

public final class LeadSpecification {

    private LeadSpecification() {
    }

    public static Specification<LeadJpaEntity> withFilters(String nome, String email, String origem) {
        return Specification
                .where(containsNome(nome))
                .and(containsEmail(email))
                .and(equalsOrigem(origem));
    }

    private static Specification<LeadJpaEntity> containsNome(String nome) {
        if (nome == null || nome.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.like(
                cb.lower(root.get("nome")),
                "%" + nome.toLowerCase() + "%"
        );
    }

    private static Specification<LeadJpaEntity> containsEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.like(
                cb.lower(root.get("email")),
                "%" + email.toLowerCase() + "%"
        );
    }

    private static Specification<LeadJpaEntity> equalsOrigem(String origem) {
        if (origem == null || origem.isBlank()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(
                cb.lower(root.get("origem")),
                origem.toLowerCase()
        );
    }
}
