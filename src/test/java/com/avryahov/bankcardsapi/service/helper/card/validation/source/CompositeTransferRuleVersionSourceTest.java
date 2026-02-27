package com.avryahov.bankcardsapi.service.helper.card.validation.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompositeTransferRuleVersionSourceTest {

    @Mock
    private TransferRuleVersionSource propertiesTransferRuleVersionSource;

    @Mock
    private TransferRuleVersionSource dbTransferRuleVersionSource;

    @Test
    void getActiveRuleVersionsShouldUseDbAsPriorityAndKeepFallbackFromProperties() {
        when(propertiesTransferRuleVersionSource.getActiveRuleVersions(TransferValidationPhase.POST_LOCK))
                .thenReturn(Map.of("ownership", 1, "active_status", 1));
        when(dbTransferRuleVersionSource.getActiveRuleVersions(TransferValidationPhase.POST_LOCK))
                .thenReturn(Map.of("ownership", 2));

        CompositeTransferRuleVersionSource source = new CompositeTransferRuleVersionSource(
                propertiesTransferRuleVersionSource,
                dbTransferRuleVersionSource
        );

        Map<String, Integer> result = source.getActiveRuleVersions(TransferValidationPhase.POST_LOCK);

        assertEquals(2, result.get("ownership"));
        assertEquals(1, result.get("active_status"));
    }
}
