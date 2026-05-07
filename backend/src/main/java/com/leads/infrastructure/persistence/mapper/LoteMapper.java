package com.leads.infrastructure.persistence.mapper;

import com.leads.domain.model.Lote;
import com.leads.domain.model.LoteStatus;
import com.leads.infrastructure.persistence.entity.LoteJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface LoteMapper {

    @Mapping(target = "status", source = "status", qualifiedByName = "statusToEnum")
    Lote toDomain(LoteJpaEntity entity);

    @Mapping(target = "status", source = "status", qualifiedByName = "statusToString")
    LoteJpaEntity toEntity(Lote domain);

    @Named("statusToEnum")
    default LoteStatus statusToEnum(String status) {
        return LoteStatus.valueOf(status);
    }

    @Named("statusToString")
    default String statusToString(LoteStatus status) {
        return status.name();
    }
}
