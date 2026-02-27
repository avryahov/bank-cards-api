package com.avryahov.bankcardsapi.controller;

import com.avryahov.bankcardsapi.controller.metadata.CardControllerMetadata;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardCreateRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardFilterRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardTransferRequest;
import com.avryahov.bankcardsapi.domain.dto.request.cards.CardUpdateRequest;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardCollectionResponse;
import com.avryahov.bankcardsapi.domain.dto.response.cards.CardResponse;
import com.avryahov.bankcardsapi.domain.dto.wrapper.ApiResponse;
import com.avryahov.bankcardsapi.security.UserDetailsImpl;
import com.avryahov.bankcardsapi.service.ICardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(CardControllerMetadata.BASE_PATH)
@RequiredArgsConstructor
public class CardController implements CardControllerMetadata {

    private final ICardService cardService;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CardResponse>> createCard(@Valid @RequestBody CardCreateRequest request) {
        CardResponse response = cardService.createCard(request);
        return ResponseEntity.status(201).body(ApiResponse.created(response));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CardResponse>> getCardById(@PathVariable Long cardId) {
        return ResponseEntity.ok(ApiResponse.ok(cardService.getCardById(cardId)));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CardCollectionResponse>> searchCards(
            @Valid @RequestBody(required = false) CardFilterRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(cardService.getCards(request)));
    }

    @Override
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<CardResponse>> getMyCardById(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long cardId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(cardService.getCardByIdForUser(userDetails.getId(), cardId)));
    }

    @Override
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<CardCollectionResponse>> searchMyCards(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody(required = false) CardFilterRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(cardService.getCardsForUser(userDetails.getId(), request)));
    }

    @Override
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<CardResponse>> updateMyCard(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long cardId,
            @Valid @RequestBody CardUpdateRequest request
    ) {
        CardResponse response = cardService.updateCardForUser(userDetails.getId(), cardId, request);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<CardResponse>> blockMyCard(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @PathVariable Long cardId
    ) {
        CardResponse response = cardService.blockCardForUser(userDetails.getId(), cardId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @Override
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<String>> transferBetweenMyCards(
            @AuthenticationPrincipal UserDetailsImpl userDetails,
            @Valid @RequestBody CardTransferRequest request
    ) {
        cardService.transferBetweenOwnCards(
                userDetails.getId(),
                request.getFromCardId(),
                request.getToCardId(),
                request.getAmount()
        );
        return ResponseEntity.ok(ApiResponse.ok("Transfer completed"));
    }
}
