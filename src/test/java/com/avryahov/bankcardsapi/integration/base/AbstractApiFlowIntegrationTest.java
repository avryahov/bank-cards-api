package com.avryahov.bankcardsapi.integration.base;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.avryahov.bankcardsapi.domain.dto.request.auth.LoginRequest;
import com.avryahov.bankcardsapi.domain.dto.request.auth.RegisterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardTransferRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.domain.entity.UserEntity;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.properties.auth.JwtProperties;
import com.avryahov.bankcardsapi.repository.card.CardRepository;
import com.avryahov.bankcardsapi.repository.user.UserRepository;
import com.avryahov.bankcardsapi.testsupport.JwtTestTokenFactory;
import com.avryahov.bankcardsapi.testsupport.TestApiPaths;
import com.avryahov.bankcardsapi.testsupport.TestConstants;
import com.avryahov.bankcardsapi.testsupport.TestDataFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
public abstract class AbstractApiFlowIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected CardRepository cardRepository;

    @Autowired
    protected JwtProperties jwtProperties;

    protected MockMvc mockMvc;

    private final Set<String> createdUserEmails = new HashSet<>();
    private SeedSnapshot seedSnapshot;

    @BeforeEach
    void setUpMockMvcAndSeedSnapshot() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
        seedSnapshot = SeedSnapshot.capture(userRepository, cardRepository);
    }

    @AfterEach
    void cleanUpCreatedDataAndVerifySeed() {
        for (String email : createdUserEmails) {
            userRepository.findByEmail(email).ifPresent(userRepository::delete);
        }
        createdUserEmails.clear();
        seedSnapshot.assertUnchanged(userRepository, cardRepository);
    }

    @Test
    void fullApiFlowShouldWorkForAdminAndUser() throws Exception {
        String userEmail = uniqueEmail("api-flow");
        registerUser(userEmail);
        String userToken = loginAndGetBearerToken(userEmail, TestConstants.PASSWORD);
        String adminToken = createAdminBearerToken();

        long firstCardId = createCardAsAdminAndGetId(adminToken, userEmail, new BigDecimal("500.00"));
        long secondCardId = createCardAsAdminAndGetId(adminToken, userEmail, new BigDecimal("50.00"));

        mockMvc.perform(
                        post(TestApiPaths.CARD_MY_SEARCH)
                                .header(TestConstants.AUTH_HEADER, userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(TestDataFactory.cardFilterRequest()))
                )
                .andExpect(status().isOk());

        mockMvc.perform(
                        get(TestApiPaths.myCardById(firstCardId))
                                .header(TestConstants.AUTH_HEADER, userToken)
                )
                .andExpect(status().isOk());

        CardUpdateRequest updateRequest = TestDataFactory.cardUpdateRequest(
                CardStatus.ACTIVE,
                LocalDate.now().plusYears(5)
        );
        mockMvc.perform(
                        patch(TestApiPaths.myCardById(firstCardId))
                                .header(TestConstants.AUTH_HEADER, userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest))
                )
                .andExpect(status().isOk());

        CardTransferRequest transferRequest = TestDataFactory.cardTransferRequest(
                firstCardId,
                secondCardId,
                new BigDecimal("100.00")
        );
        mockMvc.perform(
                        post(TestApiPaths.CARD_MY_TRANSFER)
                                .header(TestConstants.AUTH_HEADER, userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(transferRequest))
                )
                .andExpect(status().isOk());

        CardEntity firstCard = cardRepository.findById(firstCardId).orElseThrow();
        CardEntity secondCard = cardRepository.findById(secondCardId).orElseThrow();
        assertEquals(new BigDecimal("400.00"), firstCard.getBalance());
        assertEquals(new BigDecimal("150.00"), secondCard.getBalance());

        mockMvc.perform(
                        patch(TestApiPaths.myCardBlock(secondCardId))
                                .header(TestConstants.AUTH_HEADER, userToken)
                )
                .andExpect(status().isOk());

        CardEntity blockedCard = cardRepository.findById(secondCardId).orElseThrow();
        assertEquals(CardStatus.BLOCKED, blockedCard.getStatus());
    }

    @Test
    void brokenFlowShouldReturnExpectedErrors() throws Exception {
        String userEmail = uniqueEmail("api-broken");
        registerUser(userEmail);
        String userToken = loginAndGetBearerToken(userEmail, TestConstants.PASSWORD);
        String adminToken = createAdminBearerToken();

        LoginRequest invalidLogin = TestDataFactory.loginRequest(userEmail, "wrong-password");
        mockMvc.perform(
                        post(TestApiPaths.AUTH_LOGIN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidLogin))
                )
                .andExpect(status().isUnauthorized());

        mockMvc.perform(
                        post(TestApiPaths.CARD_CREATE)
                                .header(TestConstants.AUTH_HEADER, userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(
                                        TestDataFactory.cardCreateRequest(
                                                userEmail,
                                                new BigDecimal("10.00"),
                                                LocalDate.now().plusYears(3)
                                        )
                                ))
                )
                .andExpect(status().isForbidden());

        mockMvc.perform(
                        post(TestApiPaths.CARD_CREATE)
                                .header(TestConstants.AUTH_HEADER, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(
                                        TestDataFactory.cardCreateRequest(
                                                uniqueEmail("missing"),
                                                new BigDecimal("10.00"),
                                                LocalDate.now().plusYears(3)
                                        )
                                ))
                )
                .andExpect(status().isNotFound());

        mockMvc.perform(
                        post(TestApiPaths.CARD_MY_TRANSFER)
                                .header(TestConstants.AUTH_HEADER, userToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{broken-json}")
                )
                .andExpect(status().isBadRequest());
    }

    protected String uniqueEmail(String prefix) {
        return prefix + "." + System.nanoTime() + "@example.com";
    }

    protected void registerUser(String email) throws Exception {
        RegisterRequest registerRequest = TestDataFactory.registerRequest(email);
        mockMvc.perform(
                        post(TestApiPaths.AUTH_REGISTER)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerRequest))
                )
                .andExpect(status().isCreated());
        createdUserEmails.add(email);
    }

    protected String loginAndGetBearerToken(String email, String password) throws Exception {
        LoginRequest loginRequest = TestDataFactory.loginRequest(email, password);
        MvcResult result = mockMvc.perform(
                        post(TestApiPaths.AUTH_LOGIN)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginRequest))
                )
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        String token = root.path("body").path("accessToken").asText();
        assertNotNull(token);
        assertFalse(token.isBlank());
        return "Bearer " + token;
    }

    protected long createCardAsAdminAndGetId(String adminToken, String ownerEmail, BigDecimal initialBalance)
            throws Exception {
        UserEntity owner = userRepository.findByEmail(ownerEmail).orElseThrow();
        Set<Long> before = ownerCardIds(owner.getId());

        mockMvc.perform(
                        post(TestApiPaths.CARD_CREATE)
                                .header(TestConstants.AUTH_HEADER, adminToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(
                                        TestDataFactory.cardCreateRequest(
                                                ownerEmail,
                                                initialBalance,
                                                LocalDate.now().plusYears(3)
                                        )
                                ))
                )
                .andExpect(status().isCreated());

        Set<Long> after = ownerCardIds(owner.getId());
        after.removeAll(before);
        assertFalse(after.isEmpty());
        return after.iterator().next();
    }

    protected String createAdminBearerToken() {
        return JwtTestTokenFactory.createBearerToken(
                TestConstants.ADMIN_EMAIL,
                "ADMIN",
                jwtProperties.getSecret(),
                jwtProperties.getExpiration()
        );
    }

    private Set<Long> ownerCardIds(Long ownerId) {
        List<CardEntity> cards = cardRepository.findAllByOwnerIdNative(ownerId);
        Set<Long> ids = new HashSet<>();
        for (CardEntity card : cards) {
            ids.add(card.getId());
        }
        return ids;
    }

    private record SeedSnapshot(
            boolean adminUserExists,
            boolean seededUserExists,
            Optional<CardState> firstCard,
            Optional<CardState> secondCard
    ) {

        static SeedSnapshot capture(UserRepository userRepository, CardRepository cardRepository) {
            boolean adminExists = userRepository.findByEmail(TestConstants.ADMIN_EMAIL).isPresent();
            boolean seededExists = userRepository.findByEmail(TestConstants.SEEDED_USER_EMAIL).isPresent();
            Optional<CardState> first = cardRepository.findById(1L).map(CardState::fromEntity);
            Optional<CardState> second = cardRepository.findById(2L).map(CardState::fromEntity);
            return new SeedSnapshot(adminExists, seededExists, first, second);
        }

        void assertUnchanged(UserRepository userRepository, CardRepository cardRepository) {
            assertEquals(adminUserExists, userRepository.findByEmail(TestConstants.ADMIN_EMAIL).isPresent());
            assertEquals(seededUserExists, userRepository.findByEmail(TestConstants.SEEDED_USER_EMAIL).isPresent());

            Optional<CardState> currentFirst = cardRepository.findById(1L).map(CardState::fromEntity);
            Optional<CardState> currentSecond = cardRepository.findById(2L).map(CardState::fromEntity);
            assertEquals(firstCard, currentFirst);
            assertEquals(secondCard, currentSecond);
        }
    }

    private record CardState(BigDecimal balance, CardStatus status) {

        static CardState fromEntity(CardEntity cardEntity) {
            return new CardState(cardEntity.getBalance(), cardEntity.getStatus());
        }
    }
}
