package com.avryahov.bankcardsapi.repository.base;

import com.avryahov.bankcardsapi.domain.entity.base.IEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface ISpecificationRepository<E extends IEntity>
        extends IEntityRepository<E>, JpaSpecificationExecutor<E> {
}
