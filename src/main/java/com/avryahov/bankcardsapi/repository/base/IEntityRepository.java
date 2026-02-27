package com.avryahov.bankcardsapi.repository.base;

import com.avryahov.bankcardsapi.domain.entity.base.IEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface IEntityRepository<E extends IEntity> extends JpaRepository<E, Long> {
}
