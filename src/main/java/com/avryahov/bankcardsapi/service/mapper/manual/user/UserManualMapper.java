package com.avryahov.bankcardsapi.service.mapper.manual.user;

import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserBriefResponse;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserResponse;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.service.mapper.manual.base.EntityDtoMapper;

public interface UserManualMapper extends EntityDtoMapper<UserEntity, UserResponse> {

    UserBriefResponse toBriefDto(UserEntity entity);

    UserEntity fromRegisterRequest(RegisterRequest request, String passwordHash);
}
