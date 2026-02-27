package com.avryahov.bankcardsapi.service.mapper.manual.user;

import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserBriefResponse;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserResponse;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.UserRole;
import com.avryahov.bankcardsapi.service.mapper.manual.base.AbstractEntityDtoMapper;
import org.springframework.stereotype.Component;

@Component
public class UserManualMapperImpl extends AbstractEntityDtoMapper<UserEntity, UserResponse> implements UserManualMapper {

    @Override
    protected UserResponse mapToDto(UserEntity entity) {
        UserResponse dto = new UserResponse();
        dto.setFirstname(entity.getFirstname());
        dto.setLastname(entity.getLastname());
        dto.setEmail(entity.getEmail());
        return dto;
    }

    @Override
    protected UserEntity mapToEntity(UserResponse dto) {
        UserEntity entity = new UserEntity();
        entity.setFirstname(dto.getFirstname());
        entity.setLastname(dto.getLastname());
        entity.setEmail(dto.getEmail());
        entity.setRole(UserRole.USER);
        return entity;
    }

    @Override
    public UserBriefResponse toBriefDto(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        UserBriefResponse dto = new UserBriefResponse();
        dto.setFirstname(entity.getFirstname());
        dto.setLastname(entity.getLastname());
        dto.setEmail(entity.getEmail());
        return dto;
    }

    @Override
    public UserEntity fromRegisterRequest(RegisterRequest request, String passwordHash) {
        if (request == null) {
            return null;
        }

        UserEntity entity = new UserEntity();
        entity.setFirstname(request.getFirstname());
        entity.setLastname(request.getLastname());
        entity.setEmail(request.getEmail());
        entity.setPasswordHash(passwordHash);
        entity.setRole(UserRole.USER);
        return entity;
    }
}
