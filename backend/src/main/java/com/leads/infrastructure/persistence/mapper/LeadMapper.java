package com.leads.infrastructure.persistence.mapper;

import com.leads.domain.model.Lead;
import com.leads.infrastructure.persistence.entity.LeadJpaEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LeadMapper {

    Lead toDomain(LeadJpaEntity entity);

    LeadJpaEntity toEntity(Lead domain);

    List<Lead> toDomainList(List<LeadJpaEntity> entities);

    List<LeadJpaEntity> toEntityList(List<Lead> domains);
}
