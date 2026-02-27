package com.avryahov.bankcardsapi.integration.db;

import com.avryahov.bankcardsapi.integration.base.AbstractApiFlowIntegrationTest;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

@EnabledIfSystemProperty(named = "it.real-db", matches = "true")
class RealDbApiFlowIntegrationTest extends AbstractApiFlowIntegrationTest {
}
