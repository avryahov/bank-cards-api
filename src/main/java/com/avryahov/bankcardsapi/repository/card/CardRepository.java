package com.avryahov.bankcardsapi.repository.card;

import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.repository.base.ISpecificationRepository;
import com.avryahov.bankcardsapi.repository.specification.card.CardFilterSpecification;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends ISpecificationRepository<CardEntity> {

    Optional<CardEntity> findByCardNumber(String cardNumber);

    @Query("select c from CardEntity c join fetch c.owner where c.id = :id")
    Optional<CardEntity> findByIdWithOwner(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CardEntity c join fetch c.owner where c.id = :id")
    Optional<CardEntity> findByIdWithOwnerForUpdate(@Param("id") Long id);

    @Query("select c from CardEntity c where c.owner.id = :ownerId and c.status = :status")
    List<CardEntity> findAllByOwnerAndStatus(@Param("ownerId") Long ownerId, @Param("status") CardStatus status);

    @Query(value = "select * from cards c where c.owner_id = :ownerId order by c.created_at desc", nativeQuery = true)
    List<CardEntity> findAllByOwnerIdNative(@Param("ownerId") Long ownerId);

    default Page<CardEntity> findAllByFilter(CardFilterRequest request, Pageable pageable) {
        return findAll(
                CardFilterSpecification.fromRequest(request),
                pageable
        );
    }

    default Page<CardEntity> findAllByOwnerAndFilter(Long ownerId, CardFilterRequest request, Pageable pageable) {
        return findAll(
                CardFilterSpecification.fromRequestForOwner(request, ownerId),
                pageable
        );
    }
}
