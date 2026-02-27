package com.avryahov.bankcardsapi.service.mapper.manual.user;

import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserBriefResponse;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserResponse;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserManualMapperImplTest {

    private UserManualMapperImpl mapper;

    @BeforeEach
    void setUp() {
        mapper = new UserManualMapperImpl();
    }

    @Test
    void toDto_shouldMapAllUserFields() {
        UserEntity entity = new UserEntity();
        entity.setFirstname("Ivan");
        entity.setLastname("Ivanov");
        entity.setEmail("ivan@example.com");

        UserResponse dto = mapper.toDto(entity);

        assertNotNull(dto);
        assertEquals("Ivan", dto.getFirstname());
        assertEquals("Ivanov", dto.getLastname());
        assertEquals("ivan@example.com", dto.getEmail());
    }

    @Test
    void toEntity_shouldMapAllUserFieldsAndDefaultRole() {
        UserResponse dto = new UserResponse();
        dto.setFirstname("Petr");
        dto.setLastname("Petrov");
        dto.setEmail("petr@example.com");

        UserEntity entity = mapper.toEntity(dto);

        assertNotNull(entity);
        assertEquals("Petr", entity.getFirstname());
        assertEquals("Petrov", entity.getLastname());
        assertEquals("petr@example.com", entity.getEmail());
        assertEquals(UserRole.USER, entity.getRole());
    }

    @Test
    void toBriefDto_shouldMapUserFields() {
        UserEntity entity = new UserEntity();
        entity.setFirstname("Anna");
        entity.setLastname("Sidorova");
        entity.setEmail("anna@example.com");

        UserBriefResponse dto = mapper.toBriefDto(entity);

        assertNotNull(dto);
        assertEquals("Anna", dto.getFirstname());
        assertEquals("Sidorova", dto.getLastname());
        assertEquals("anna@example.com", dto.getEmail());
    }

    @Test
    void fromRegisterRequest_shouldMapRequestAndPasswordHash() {
        RegisterRequest request = new RegisterRequest();
        request.setFirstname("Olga");
        request.setLastname("Smirnova");
        request.setEmail("olga@example.com");
        request.setPassword("ignored-by-mapper");

        UserEntity entity = mapper.fromRegisterRequest(request, "hash-123");

        assertNotNull(entity);
        assertEquals("Olga", entity.getFirstname());
        assertEquals("Smirnova", entity.getLastname());
        assertEquals("olga@example.com", entity.getEmail());
        assertEquals("hash-123", entity.getPasswordHash());
        assertEquals(UserRole.USER, entity.getRole());
    }

    @Test
    void nullInputs_shouldReturnNull() {
        assertNull(mapper.toDto(null));
        assertNull(mapper.toEntity(null));
        assertNull(mapper.toBriefDto(null));
        assertNull(mapper.fromRegisterRequest(null, "hash"));
    }

    @Test
    void toDtoList_shouldSkipNullItems() {
        UserEntity first = new UserEntity();
        first.setFirstname("A");
        first.setLastname("B");
        first.setEmail("a@example.com");

        List<UserResponse> result = mapper.toDtoList(Arrays.asList(first, null));

        assertEquals(1, result.size());
        assertEquals("a@example.com", result.get(0).getEmail());
    }
}
