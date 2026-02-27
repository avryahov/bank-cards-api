package com.avryahov.bankcardsapi.service.helper.card.validation.source;

import com.avryahov.bankcardsapi.properties.validation.TransferValidationProperties;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("propertiesTransferRuleVersionSource")
@RequiredArgsConstructor
public class PropertiesTransferRuleVersionSource implements TransferRuleVersionSource {

    private final TransferValidationProperties transferValidationProperties;

    @Override
    public Map<String, Integer> getActiveRuleVersions(TransferValidationPhase phase) {
        return new HashMap<>(transferValidationProperties.getActiveRuleVersions());
    }
}
