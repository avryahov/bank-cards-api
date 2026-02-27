package com.avryahov.bankcardsapi.service.mapper.manual.base;

import com.avryahov.bankcardsapi.domain.entity.base.IEntity;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public interface EntityDtoMapper<E extends IEntity, D> {

    D toDto(E entity);

    E toEntity(D dto);

    default List<D> toDtoList(Collection<E> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        return entities.stream()
                .map(this::toDto)
                .filter(Objects::nonNull)
                .toList();
    }

    default List<E> toEntityList(Collection<D> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return Collections.emptyList();
        }
        return dtos.stream()
                .map(this::toEntity)
                .filter(Objects::nonNull)
                .toList();
    }
}
