package com.avryahov.bankcardsapi.service.helper.card.validation.source;

import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
public class CompositeTransferRuleVersionSource implements TransferRuleVersionSource {

    private final TransferRuleVersionSource propertiesSource;
    private final TransferRuleVersionSource dbSource;

    public CompositeTransferRuleVersionSource(
            @Qualifier("propertiesTransferRuleVersionSource") TransferRuleVersionSource propertiesSource,
            @Qualifier("dbTransferRuleVersionSource") TransferRuleVersionSource dbSource
    ) {
        this.propertiesSource = propertiesSource;
        this.dbSource = dbSource;
    }

    @Override
    public Map<String, Integer> getActiveRuleVersions(TransferValidationPhase phase) {
        Map<String, Integer> merged = new HashMap<>(propertiesSource.getActiveRuleVersions(phase));
        merged.putAll(dbSource.getActiveRuleVersions(phase));
        return merged;
    }
}
