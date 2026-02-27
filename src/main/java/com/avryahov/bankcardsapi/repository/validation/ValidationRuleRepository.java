package com.avryahov.bankcardsapi.repository.validation;

import com.avryahov.bankcardsapi.domain.entity.ValidationRuleEntity;
import com.avryahov.bankcardsapi.repository.base.IEntityRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ValidationRuleRepository extends IEntityRepository<ValidationRuleEntity> {

    @Query("""
            select r
            from ValidationRuleEntity r
            where r.domain = :domain
                and r.phase = :phase
                and r.enabled = true
                and r.effectiveFrom <= :now
                and (r.effectiveTo is null or r.effectiveTo > :now)
            """)
    List<ValidationRuleEntity> findActiveRulesByDomainAndPhase(
            @Param("domain") String domain,
            @Param("phase") String phase,
            @Param("now") LocalDateTime now
    );
}
