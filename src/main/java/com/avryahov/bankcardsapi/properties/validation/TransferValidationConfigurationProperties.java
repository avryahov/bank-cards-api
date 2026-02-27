package com.avryahov.bankcardsapi.properties.validation;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.validation.transfer")
public class TransferValidationConfigurationProperties implements TransferValidationProperties {

    private Map<String, Integer> activeRuleVersions = new HashMap<>();

    @Override
    public Map<String, Integer> getActiveRuleVersions() {
        return activeRuleVersions;
    }

    public void setActiveRuleVersions(Map<String, Integer> activeRuleVersions) {
        this.activeRuleVersions = activeRuleVersions == null ? new HashMap<>() : activeRuleVersions;
    }
}
