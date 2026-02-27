package com.avryahov.bankcardsapi.testsupport;

import com.fasterxml.jackson.databind.ObjectMapper;

public final class TestObjectMapperFactory {

    private TestObjectMapperFactory() {
    }

    public static ObjectMapper create() {
        return new ObjectMapper().findAndRegisterModules();
    }
}
