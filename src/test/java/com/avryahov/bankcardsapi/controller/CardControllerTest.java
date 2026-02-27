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
import com.avryahov.bankcardsapi.domain.dto.response.common.PaginationMeta;
import com.avryahov.bankcardsapi.domain.dto.response.users.UserBriefResponse;
import com.avryahov.bankcardsapi.domain.enums.CardSortField;
import com.avryahov.bankcardsapi.domain.enums.CardStatus;
import com.avryahov.bankcardsapi.domain.enums.SortDirection;
import com.avryahov.bankcardsapi.service.ICardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SpringExtension.class)
class CardControllerTest {

    private MockMvc mockMvc;

    private ICardService cardService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        cardService = mock(ICardService.class);
        objectMapper = new ObjectMapper().findAndRegisterModules();
        CardController controller = new CardController(cardService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void createCardShouldReturnCreatedWrapper() throws Exception {
        CardCreateRequest request = CardCreateRequest.builder()
                .ownerEmail("user@example.com")
                .initialBalance(new BigDecimal("1000.00"))
                .expiryDate(LocalDate.now().plusYears(3))
                .build();

        CardResponse response = cardResponse();
        when(cardService.createCard(any(CardCreateRequest.class))).thenReturn(response);

        mockMvc.perform(
                        post("/api/v1/cards")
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
        when(cardService.getCardById(10L)).thenReturn(cardResponse());

        mockMvc.perform(get("/api/v1/cards/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(200)))
                .andExpect(jsonPath("$.body.maskedCardNumber", is("**** **** **** 4444")));

        verify(cardService).getCardById(10L);
    }

    @Test
    void searchCardsShouldReturnCollectionWrapper() throws Exception {
        CardCollectionResponse response = CardCollectionResponse.builder()
                .items(List.of(cardResponse()))
                .meta(PaginationMeta.builder()
                        .pageNumber(0)
                        .pageSize(10)
                        .totalItems(1)
                        .totalPages(1)
                        .sortBy(CardSortField.CREATED_AT)
                        .sortDirection(SortDirection.DESC)
                        .build())
                .build();

        when(cardService.getCards(any(CardFilterRequest.class))).thenReturn(response);

        mockMvc.perform(
                        post("/api/v1/cards/search")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.items", hasSize(1)))
                .andExpect(jsonPath("$.body.meta.totalItems", is(1)));
    }

    private CardResponse cardResponse() {
        UserBriefResponse owner = UserBriefResponse.builder()
                .firstname("Ivan")
                .lastname("Ivanov")
                .email("user@example.com")
                .build();
        return CardResponse.builder()
                .maskedCardNumber("**** **** **** 4444")
                .balance(new BigDecimal("1000.00"))
                .expiryDate(LocalDate.of(2030, 12, 31))
                .status(CardStatus.ACTIVE)
                .owner(owner)
                .build();
    }
}
