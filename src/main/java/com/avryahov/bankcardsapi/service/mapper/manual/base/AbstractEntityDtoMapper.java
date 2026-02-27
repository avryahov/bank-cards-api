package com.avryahov.bankcardsapi.service.mapper.manual.base;

import com.avryahov.bankcardsapi.domain.entity.base.IEntity;

public abstract class AbstractEntityDtoMapper<E extends IEntity, D> implements EntityDtoMapper<E, D> {

    @Override
    public D toDto(E entity) {
        if (entity == null) {
            return null;
        }
        return mapToDto(entity);
    }

    @Override
    public E toEntity(D dto) {
        if (dto == null) {
            return null;
        }
        return mapToEntity(dto);
    }

    protected abstract D mapToDto(E entity);

    protected abstract E mapToEntity(D dto);
}
