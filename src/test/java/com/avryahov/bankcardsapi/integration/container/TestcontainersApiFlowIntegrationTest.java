package com.avryahov.bankcardsapi.integration.container;

import com.avryahov.bankcardsapi.integration.base.AbstractApiFlowIntegrationTest;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@EnabledIfSystemProperty(named = "it.testcontainers", matches = "true")
class TestcontainersApiFlowIntegrationTest extends AbstractApiFlowIntegrationTest {

    @DynamicPropertySource
    static void registerDatasourceProperties(DynamicPropertyRegistry registry) {
        registry.add(
                "spring.datasource.url",
                () -> "jdbc:tc:postgresql:16-alpine:///bankcards_it?TC_DAEMON=true"
        );
        registry.add("spring.datasource.username", () -> "bank_user");
        registry.add("spring.datasource.password", () -> "bank_password");
        registry.add("spring.datasource.driver-class-name", () -> "org.testcontainers.jdbc.ContainerDatabaseDriver");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.liquibase.enabled", () -> true);
        registry.add("spring.liquibase.contexts", () -> "test");
    }
}
