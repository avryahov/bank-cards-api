package com.avryahov.bankcardsapi.config;

import javax.sql.DataSource;
import liquibase.integration.spring.SpringLiquibase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LiquibaseConfig {

    private static final String LIQUIBASE_BEAN_NAME = "springLiquibase";
    private static final String ENTITY_MANAGER_FACTORY_BEAN_NAME = "entityManagerFactory";

    @Bean
    public SpringLiquibase springLiquibase(
            DataSource dataSource,
            @Value("${spring.liquibase.change-log}") String changeLog,
            @Value("${spring.liquibase.contexts:}") String contexts,
            @Value("${spring.liquibase.default-schema:}") String defaultSchema,
            @Value("${spring.liquibase.enabled:true}") boolean enabled) {
        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog(changeLog);
        liquibase.setShouldRun(enabled);
        if (!contexts.isBlank()) {
            liquibase.setContexts(contexts);
        }
        if (!defaultSchema.isBlank()) {
            liquibase.setDefaultSchema(defaultSchema);
        }
        return liquibase;
    }

    @Bean
    public static BeanFactoryPostProcessor entityManagerDependsOnLiquibase() {
        return (ConfigurableListableBeanFactory beanFactory) -> {
            if (!beanFactory.containsBeanDefinition(ENTITY_MANAGER_FACTORY_BEAN_NAME)) {
                return;
            }
            var beanDefinition = beanFactory.getBeanDefinition(ENTITY_MANAGER_FACTORY_BEAN_NAME);
            var dependsOn = beanDefinition.getDependsOn();
            if (dependsOn == null || dependsOn.length == 0) {
                beanDefinition.setDependsOn(LIQUIBASE_BEAN_NAME);
                return;
            }
            for (String dependency : dependsOn) {
                if (LIQUIBASE_BEAN_NAME.equals(dependency)) {
                    return;
                }
            }
            String[] updated = new String[dependsOn.length + 1];
            System.arraycopy(dependsOn, 0, updated, 0, dependsOn.length);
            updated[dependsOn.length] = LIQUIBASE_BEAN_NAME;
            beanDefinition.setDependsOn(updated);
        };
    }
}
