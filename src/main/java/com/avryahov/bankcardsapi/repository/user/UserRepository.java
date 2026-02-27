package com.avryahov.bankcardsapi.repository.user;

import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.repository.base.ISpecificationRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends ISpecificationRepository<UserEntity> {

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("select u from UserEntity u left join fetch u.cards where u.id = :id")
    Optional<UserEntity> findByIdWithCards(@Param("id") Long id);

    @Query(value = "select * from users u where u.role = :role limit :limit", nativeQuery = true)
    java.util.List<UserEntity> findTopByRoleNative(@Param("role") String role, @Param("limit") int limit);
}
