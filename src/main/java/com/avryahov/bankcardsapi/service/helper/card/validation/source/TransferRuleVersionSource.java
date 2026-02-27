package com.avryahov.bankcardsapi.service.helper.card.validation.source;

import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import java.util.Map;

public interface TransferRuleVersionSource {

    Map<String, Integer> getActiveRuleVersions(TransferValidationPhase phase);
}
