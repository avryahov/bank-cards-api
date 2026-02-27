package com.avryahov.bankcardsapi.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.service.ICardService;
import com.avryahov.bankcardsapi.testsupport.TestApiPaths;
import com.avryahov.bankcardsapi.testsupport.TestConstants;
import com.avryahov.bankcardsapi.testsupport.TestDataFactory;
import com.avryahov.bankcardsapi.testsupport.TestObjectMapperFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(SpringExtension.class)
class CardControllerTest {

    private MockMvc mockMvc;

    private ICardService cardService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        cardService = mock(ICardService.class);
        objectMapper = TestObjectMapperFactory.create();
        CardController controller = new CardController(cardService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void createCardShouldReturnCreatedWrapper() throws Exception {
        CardCreateRequest request = TestDataFactory.cardCreateRequest(
                TestConstants.USER_EMAIL,
                new BigDecimal("1000.00"),
                LocalDate.now().plusYears(3)
        );

        CardResponse response = TestDataFactory.cardResponse(
                TestConstants.USER_EMAIL,
                "**** **** **** 4444",
                new BigDecimal("1000.00"),
                CardStatus.ACTIVE
        );
        when(cardService.createCard(any(CardCreateRequest.class))).thenReturn(response);

        mockMvc.perform(
                        post(TestApiPaths.CARD_CREATE)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", is(201)))
                .andExpect(jsonPath("$.body.status", is("ACTIVE")))
                .andExpect(jsonPath("$.body.owner.email", is("user@example.com")));

        verify(cardService).createCard(any(CardCreateRequest.class));
    }

    @Test
    void getCardByIdShouldReturnOkWrapper() throws Exception {
        when(cardService.getCardById(10L)).thenReturn(TestDataFactory.cardResponse(
                TestConstants.USER_EMAIL,
                "**** **** **** 4444",
                new BigDecimal("1000.00"),
                CardStatus.ACTIVE
        ));

        mockMvc.perform(get(TestApiPaths.cardById(10L)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.body.maskedCardNumber", is("**** **** **** 4444")));

        verify(cardService).getCardById(10L);
    }

    @Test
    void searchCardsShouldReturnCollectionWrapper() throws Exception {
        CardResponse cardResponse = TestDataFactory.cardResponse(
                TestConstants.USER_EMAIL,
                "**** **** **** 4444",
                new BigDecimal("1000.00"),
                CardStatus.ACTIVE
        );
        CardCollectionResponse response = TestDataFactory.cardCollectionResponse(cardResponse);

        when(cardService.getCards(any(CardFilterRequest.class))).thenReturn(response);

        mockMvc.perform(
                        post(TestApiPaths.CARD_SEARCH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.items", hasSize(1)))
                .andExpect(jsonPath("$.body.meta.totalItems", is(1)));
    }
}
