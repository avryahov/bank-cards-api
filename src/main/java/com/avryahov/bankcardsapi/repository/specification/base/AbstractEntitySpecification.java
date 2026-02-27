package com.avryahov.bankcardsapi.repository.specification.base;

import com.avryahov.bankcardsapi.domain.entity.base.IEntity;
import org.springframework.data.jpa.domain.Specification;

public abstract class AbstractEntitySpecification<E extends IEntity> implements Specification<E> {

    protected boolean isPresent(Object value) {
        return value != null;
    }
}
