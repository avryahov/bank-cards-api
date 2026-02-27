package com.avryahov.bankcardsapi.service.helper.card.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.avryahov.bankcardsapi.service.helper.card.validation.source.TransferRuleVersionSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransferValidationStrategyTest {

    @Mock
    private TransferRuleVersionSource transferRuleVersionSource;

    private List<String> invocations;

    @BeforeEach
    void setUp() {
        invocations = new ArrayList<>();
    }

    @Test
    void validateShouldUseConfiguredVersionsAndOrder() {
        TransferValidationRule ruleV1 = new TestRule(
                "ownership",
                1,
                20,
                TransferValidationPhase.POST_LOCK,
                invocations
        );
        TransferValidationRule ruleV2 = new TestRule(
                "ownership",
                2,
                20,
                TransferValidationPhase.POST_LOCK,
                invocations
        );
        TransferValidationRule activeStatus = new TestRule(
                "active_status",
                1,
                10,
                TransferValidationPhase.POST_LOCK,
                invocations
        );

        when(transferRuleVersionSource.getActiveRuleVersions(TransferValidationPhase.POST_LOCK))
                .thenReturn(Map.of("ownership", 2, "active_status", 1));

        TransferValidationStrategy strategy = new TransferValidationStrategy(
                List.of(ruleV1, ruleV2, activeStatus),
                transferRuleVersionSource
        );

        strategy.validate(TransferValidationContext.builder().build(), TransferValidationPhase.POST_LOCK);

        assertEquals(List.of("active_status:v1", "ownership:v2"), invocations);
    }

    @Test
    void validateShouldThrowWhenConfiguredVersionMissing() {
        TransferValidationRule ruleV1 = new TestRule(
                "ownership",
                1,
                10,
                TransferValidationPhase.POST_LOCK,
                invocations
        );
        when(transferRuleVersionSource.getActiveRuleVersions(TransferValidationPhase.POST_LOCK))
                .thenReturn(Map.of("ownership", 3));

        TransferValidationStrategy strategy = new TransferValidationStrategy(
                List.of(ruleV1),
                transferRuleVersionSource
        );

        assertThrows(
                IllegalStateException.class,
                () -> strategy.validate(TransferValidationContext.builder().build(), TransferValidationPhase.POST_LOCK)
        );
    }

    private static class TestRule implements TransferValidationRule {

        private final String ruleName;
        private final int version;
        private final int order;
        private final TransferValidationPhase phase;
        private final List<String> invocations;

        private TestRule(
                String ruleName,
                int version,
                int order,
                TransferValidationPhase phase,
                List<String> invocations
        ) {
            this.ruleName = ruleName;
            this.version = version;
            this.order = order;
            this.phase = phase;
            this.invocations = invocations;
        }

        @Override
        public String getRuleName() {
            return ruleName;
        }

        @Override
        public int getRuleVersion() {
            return version;
        }

        @Override
        public TransferValidationPhase getPhase() {
            return phase;
        }

        @Override
        public void validate(TransferValidationContext context) {
            invocations.add(ruleName + ":v" + version);
        }

        @Override
        public int getOrder() {
            return order;
        }
    }
}
