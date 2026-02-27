package com.avryahov.bankcardsapi.testsupport;

import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardTransferRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.auth.JwtResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserBriefResponse;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.CardSortField;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.domain.enums.SortDirection;
import com.avryahov.bankcardsapi.domain.enums.UserRole;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static RegisterRequest registerRequest(String email) {
        return RegisterRequest.builder()
                .firstname(TestConstants.FIRSTNAME)
                .lastname(TestConstants.LASTNAME)
                .email(email)
                .password(TestConstants.PASSWORD)
                .build();
    }

    public static LoginRequest loginRequest(String email, String password) {
        return LoginRequest.builder()
                .email(email)
                .password(password)
                .build();
    }

    public static JwtResponse jwtResponse(String token) {
        return JwtResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(86_400L)
                .build();
    }

    public static CardCreateRequest cardCreateRequest(String ownerEmail, BigDecimal balance, LocalDate expiryDate) {
        return CardCreateRequest.builder()
                .ownerEmail(ownerEmail)
                .initialBalance(balance)
                .expiryDate(expiryDate)
                .build();
    }

    public static CardUpdateRequest cardUpdateRequest(CardStatus status, LocalDate expiryDate) {
        return CardUpdateRequest.builder()
                .status(status)
                .expiryDate(expiryDate)
                .build();
    }

    public static CardTransferRequest cardTransferRequest(Long fromCardId, Long toCardId, BigDecimal amount) {
        return CardTransferRequest.builder()
                .fromCardId(fromCardId)
                .toCardId(toCardId)
                .amount(amount)
                .build();
    }

    public static CardFilterRequest cardFilterRequest() {
        return CardFilterRequest.builder().pageNumber(0).pageSize(10).build();
    }

    public static CardResponse cardResponse(String email, String maskedNumber, BigDecimal balance, CardStatus status) {
        return CardResponse.builder()
                .maskedCardNumber(maskedNumber)
                .balance(balance)
                .expiryDate(LocalDate.of(2030, 12, 31))
                .status(status)
                .owner(UserBriefResponse.builder()
                        .firstname(TestConstants.FIRSTNAME)
                        .lastname(TestConstants.LASTNAME)
                        .email(email)
                        .build())
                .build();
    }

    public static CardCollectionResponse cardCollectionResponse(CardResponse response) {
        return CardCollectionResponse.builder()
                .items(List.of(response))
                .meta(PaginationMeta.builder()
                        .pageNumber(0)
                        .pageSize(10)
                        .totalItems(1)
                        .totalPages(1)
                        .sortBy(CardSortField.CREATED_AT)
                        .sortDirection(SortDirection.DESC)
                        .build())
                .build();
    }

    public static UserEntity userEntity(Long id, String email, String passwordHash, UserRole role) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setFirstname(TestConstants.FIRSTNAME);
        user.setLastname(TestConstants.LASTNAME);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRole(role);
        return user;
    }
}
