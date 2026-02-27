package com.avryahov.bankcardsapi.service.helper.card.validation.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.avryahov.bankcardsapi.domain.entity.ValidationRuleEntity;
import com.avryahov.bankcardsapi.repository.validation.ValidationRuleRepository;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DbTransferRuleVersionSourceTest {

    @Mock
    private ValidationRuleRepository validationRuleRepository;

    @Test
    void getActiveRuleVersionsShouldPickMaxVersionPerRule() {
        ValidationRuleEntity ownershipV1 = new ValidationRuleEntity();
        ownershipV1.setRuleName("ownership");
        ownershipV1.setVersion(1);

        ValidationRuleEntity ownershipV2 = new ValidationRuleEntity();
        ownershipV2.setRuleName("ownership");
        ownershipV2.setVersion(2);

        ValidationRuleEntity activeStatusV1 = new ValidationRuleEntity();
        activeStatusV1.setRuleName("active_status");
        activeStatusV1.setVersion(1);

        when(validationRuleRepository.findActiveRulesByDomainAndPhase(
                eq("transfer"), eq("POST_LOCK"), any()
        )).thenReturn(List.of(ownershipV1, ownershipV2, activeStatusV1));

        DbTransferRuleVersionSource source = new DbTransferRuleVersionSource(validationRuleRepository);
        Map<String, Integer> versions = source.getActiveRuleVersions(TransferValidationPhase.POST_LOCK);

        assertEquals(2, versions.get("ownership"));
        assertEquals(1, versions.get("active_status"));
    }
}
