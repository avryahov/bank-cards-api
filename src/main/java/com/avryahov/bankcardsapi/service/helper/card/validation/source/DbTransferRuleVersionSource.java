package com.avryahov.bankcardsapi.service.helper.card.validation.source;

import com.avryahov.bankcardsapi.repository.validation.ValidationRuleRepository;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("dbTransferRuleVersionSource")
@RequiredArgsConstructor
public class DbTransferRuleVersionSource implements TransferRuleVersionSource {

    private static final String DOMAIN_TRANSFER = "transfer";

    private final ValidationRuleRepository validationRuleRepository;

    @Override
    public Map<String, Integer> getActiveRuleVersions(TransferValidationPhase phase) {
        Map<String, Integer> versions = new HashMap<>();
        validationRuleRepository.findActiveRulesByDomainAndPhase(
                DOMAIN_TRANSFER,
                phase.name(),
                LocalDateTime.now()
        ).forEach(entity -> versions.merge(entity.getRuleName(), entity.getVersion(), Math::max));
        return versions;
    }
}
