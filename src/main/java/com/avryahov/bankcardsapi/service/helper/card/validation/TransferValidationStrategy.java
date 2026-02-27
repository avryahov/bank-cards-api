package com.avryahov.bankcardsapi.service.helper.card.validation;

import com.avryahov.bankcardsapi.service.helper.card.validation.source.TransferRuleVersionSource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferValidationStrategy {

    private final List<TransferValidationRule> rules;
    private final TransferRuleVersionSource transferRuleVersionSource;

    public void validate(TransferValidationContext context, TransferValidationPhase phase) {
        for (TransferValidationRule rule : resolveRules(phase)) {
            rule.validate(context);
        }
    }

    private List<TransferValidationRule> resolveRules(TransferValidationPhase phase) {
        Map<String, List<TransferValidationRule>> grouped = new HashMap<>();
        for (TransferValidationRule rule : rules) {
            if (rule.getPhase() != phase) {
                continue;
            }
            grouped.computeIfAbsent(rule.getRuleName(), key -> new ArrayList<>()).add(rule);
        }

        List<TransferValidationRule> selected = new ArrayList<>();
        Map<String, Integer> versions = transferRuleVersionSource.getActiveRuleVersions(phase);
        for (Map.Entry<String, List<TransferValidationRule>> entry : grouped.entrySet()) {
            String ruleName = entry.getKey();
            List<TransferValidationRule> versionsForRule = entry.getValue();
            int preferredVersion = versions.getOrDefault(ruleName, maxVersion(versionsForRule));
            selected.add(selectVersion(ruleName, preferredVersion, versionsForRule));
        }
        selected.sort(Comparator.comparingInt(TransferValidationRule::getOrder));
        return selected;
    }

    private int maxVersion(List<TransferValidationRule> versionsForRule) {
        int max = 0;
        for (TransferValidationRule rule : versionsForRule) {
            max = Math.max(max, rule.getRuleVersion());
        }
        return max;
    }

    private TransferValidationRule selectVersion(
            String ruleName,
            int preferredVersion,
            List<TransferValidationRule> versionsForRule
    ) {
        for (TransferValidationRule rule : versionsForRule) {
            if (rule.getRuleVersion() == preferredVersion) {
                return rule;
            }
        }
        throw new IllegalStateException(
                "No validation rule version " + preferredVersion + " for rule " + ruleName
        );
    }
}
