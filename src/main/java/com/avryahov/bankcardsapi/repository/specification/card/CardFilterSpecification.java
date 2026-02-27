package com.avryahov.bankcardsapi.repository.specification.card;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFiltersDto;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.repository.specification.base.AbstractEntitySpecification;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class CardFilterSpecification extends AbstractEntitySpecification<CardEntity> {

    private final CardFiltersDto filters;
    private final Long ownerId;

    private CardFilterSpecification(CardFiltersDto filters, Long ownerId) {
        this.filters = filters;
        this.ownerId = ownerId;
    }

    public static Specification<CardEntity> fromRequest(CardFilterRequest request) {
        CardFiltersDto filters = request == null ? null : request.getFilters();
        return new CardFilterSpecification(filters, null);
    }

    public static Specification<CardEntity> fromRequestForOwner(CardFilterRequest request, Long ownerId) {
        CardFiltersDto filters = request == null ? null : request.getFilters();
        return new CardFilterSpecification(filters, ownerId);
    }

    @Override
    public Predicate toPredicate(
            jakarta.persistence.criteria.Root<CardEntity> root,
            jakarta.persistence.criteria.CriteriaQuery<?> query,
            jakarta.persistence.criteria.CriteriaBuilder cb
    ) {
        List<Predicate> predicates = new ArrayList<>();

        if (isPresent(ownerId)) {
            predicates.add(cb.equal(root.get("owner").get("id"), ownerId));
        }
        if (filters != null && isPresent(filters.getStatus())) {
            predicates.add(cb.equal(root.get("status"), filters.getStatus()));
        }
        if (filters != null && isPresent(filters.getMinBalance())) {
            predicates.add(cb.greaterThanOrEqualTo(root.get("balance"), filters.getMinBalance()));
        }
        if (filters != null && isPresent(filters.getMaxBalance())) {
            predicates.add(cb.lessThanOrEqualTo(root.get("balance"), filters.getMaxBalance()));
        }
        if (filters != null && isPresent(filters.getExpiryDateBefore())) {
            predicates.add(cb.lessThan(root.get("expiryDate"), filters.getExpiryDateBefore()));
        }

        return cb.and(predicates.toArray(new Predicate[0]));
    }
}
