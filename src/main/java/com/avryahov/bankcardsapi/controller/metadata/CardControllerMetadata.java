package com.avryahov.bankcardsapi.controller.metadata;

import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardTransferRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.wrapper.ApiResponse;
import com.avryahov.bankcardsapi.security.UserDetailsImpl;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public interface CardControllerMetadata {

  String BASE_PATH = "/api/v1/cards";
  String SEARCH_PATH = "/search";
  String MY_SEARCH_PATH = "/my/search";
  String CARD_BY_ID_PATH = "/{cardId}";
  String MY_CARD_BY_ID_PATH = "/my/{cardId}";
  String MY_CARD_BLOCK_PATH = "/my/{cardId}/block";
  String MY_TRANSFER_PATH = "/my/transfer";

  @PostMapping
  @Operation(summary = "Создание карты (ADMIN)")
  ResponseEntity<ApiResponse<CardResponse>> createCard(
      @Valid @RequestBody CardCreateRequest request);

  @GetMapping(CARD_BY_ID_PATH)
  @Operation(summary = "Получить карту по ID (ADMIN)")
  ResponseEntity<ApiResponse<CardResponse>> getCardById(@PathVariable Long cardId);

  @PostMapping(SEARCH_PATH)
  @Operation(summary = "Поиск карт с фильтрацией (ADMIN)")
  ResponseEntity<ApiResponse<CardCollectionResponse>> searchCards(
      @Valid @RequestBody(required = false) CardFilterRequest request);

  @GetMapping(MY_CARD_BY_ID_PATH)
  @Operation(summary = "Получить свою карту по ID")
  ResponseEntity<ApiResponse<CardResponse>> getMyCardById(
      @AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long cardId);

  @PostMapping(MY_SEARCH_PATH)
  @Operation(summary = "Поиск своих карт с фильтрацией")
  ResponseEntity<ApiResponse<CardCollectionResponse>> searchMyCards(
      @AuthenticationPrincipal UserDetailsImpl userDetails,
      @Valid @RequestBody(required = false) CardFilterRequest request);

  @PatchMapping(MY_CARD_BY_ID_PATH)
  @Operation(summary = "Обновить свою карту")
  ResponseEntity<ApiResponse<CardResponse>> updateMyCard(
      @AuthenticationPrincipal UserDetailsImpl userDetails,
      @PathVariable Long cardId,
      @Valid @RequestBody CardUpdateRequest request);

  @PatchMapping(MY_CARD_BLOCK_PATH)
  @Operation(summary = "Заблокировать свою карту")
  ResponseEntity<ApiResponse<CardResponse>> blockMyCard(
      @AuthenticationPrincipal UserDetailsImpl userDetails, @PathVariable Long cardId);

  @PostMapping(MY_TRANSFER_PATH)
  @Operation(summary = "Перевод между своими картами")
  ResponseEntity<ApiResponse<String>> transferBetweenMyCards(
      @AuthenticationPrincipal UserDetailsImpl userDetails,
      @Valid @RequestBody CardTransferRequest request);
}
