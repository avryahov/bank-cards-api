package com.avryahov.bankcardsapi.domain.entity.base;

import java.time.LocalDateTime;

public interface IEntity {
    Long getId();

    LocalDateTime getCreatedAt();

    LocalDateTime getUpdatedAt();
}