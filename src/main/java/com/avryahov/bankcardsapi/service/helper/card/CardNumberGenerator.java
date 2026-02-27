package com.avryahov.bankcardsapi.service.helper.card;

import com.avryahov.bankcardsapi.exception.factory.AppExceptionFactory;
import com.avryahov.bankcardsapi.repository.card.CardRepository;
import java.security.SecureRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CardNumberGenerator {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int CARD_NUMBER_LENGTH = 16;
    private static final int GENERATION_ATTEMPTS = 20;

    private final CardRepository cardRepository;

    public String generateUniqueCardNumber() {
        for (int i = 0; i < GENERATION_ATTEMPTS; i++) {
            String candidate = randomCardNumber();
            if (cardRepository.findByCardNumber(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw AppExceptionFactory.internal("Failed to generate unique card number", null);
    }

    private String randomCardNumber() {
        StringBuilder builder = new StringBuilder(CARD_NUMBER_LENGTH);
        for (int i = 0; i < CARD_NUMBER_LENGTH; i++) {
            builder.append(SECURE_RANDOM.nextInt(10));
        }
        return builder.toString();
    }
}
