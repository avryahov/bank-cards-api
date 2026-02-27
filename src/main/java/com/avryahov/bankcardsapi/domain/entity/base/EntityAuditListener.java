package com.avryahov.bankcardsapi.domain.entity.base;

import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import org.springframework.stereotype.Component;

@Component
public class EntityAuditListener {

    @PrePersist
    public void onPrePersist(Object entity) {
        if (entity instanceof AbstractEntity abstractEntity) {
            var now = java.time.LocalDateTime.now();
            abstractEntity.setCreatedAt(now);
            abstractEntity.setUpdatedAt(now);
        }
    }

    @PreUpdate
    public void onPreUpdate(Object entity) {
        if (entity instanceof AbstractEntity abstractEntity) {
            abstractEntity.setUpdatedAt(java.time.LocalDateTime.now());
        }
    }
}