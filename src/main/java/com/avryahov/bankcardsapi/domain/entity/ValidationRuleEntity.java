package com.avryahov.bankcardsapi.domain.entity;

import com.avryahov.bankcardsapi.domain.entity.base.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "validation_rules")
@Getter
@Setter
public class ValidationRuleEntity extends AbstractEntity {

    @Column(name = "domain", nullable = false, length = 50)
    private String domain;

    @Column(name = "rule_name", nullable = false, length = 100)
    private String ruleName;

    @Column(name = "version", nullable = false)
    private Integer version;

    @Column(name = "phase", nullable = false, length = 30)
    private String phase;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = Boolean.TRUE;

    @Column(name = "params_json", nullable = false)
    private String paramsJson = "{}";

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "effective_from", nullable = false)
    private LocalDateTime effectiveFrom;

    @Column(name = "effective_to")
    private LocalDateTime effectiveTo;
}
