package com.leads.infrastructure.persistence.mapper;

import com.leads.domain.model.LoteProcessamento;
import com.leads.infrastructure.persistence.entity.LoteProcessamentoJpaEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LoteProcessamentoMapper {

    LoteProcessamento toDomain(LoteProcessamentoJpaEntity entity);

    LoteProcessamentoJpaEntity toEntity(LoteProcessamento domain);
}
