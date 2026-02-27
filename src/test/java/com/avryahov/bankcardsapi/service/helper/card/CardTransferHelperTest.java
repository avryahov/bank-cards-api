package com.avryahov.bankcardsapi.service.helper.card;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.avryahov.bankcardsapi.domain.entity.CardEntity;
import com.avryahov.bankcardsapi.exception.domain.CardNotFoundException;
import com.avryahov.bankcardsapi.repository.card.CardRepository;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationPhase;
import com.avryahov.bankcardsapi.service.helper.card.validation.TransferValidationStrategy;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CardTransferHelperTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransferValidationStrategy transferValidationStrategy;

    private CardTransferHelper cardTransferHelper;

    @BeforeEach
    void setUp() {
        cardTransferHelper = new CardTransferHelper(cardRepository, transferValidationStrategy);
    }

    @Test
    void transferBetweenOwnCardsShouldValidateAndMoveMoney() {
        CardEntity from = new CardEntity();
        from.setId(10L);
        from.setBalance(new BigDecimal("100.00"));

        CardEntity to = new CardEntity();
        to.setId(20L);
        to.setBalance(new BigDecimal("30.00"));

        when(cardRepository.findByIdWithOwnerForUpdate(10L)).thenReturn(Optional.of(from));
        when(cardRepository.findByIdWithOwnerForUpdate(20L)).thenReturn(Optional.of(to));

        cardTransferHelper.transferBetweenOwnCards(1L, 10L, 20L, new BigDecimal("25.50"));

        verify(transferValidationStrategy).validate(any(), eq(TransferValidationPhase.PRE_LOCK));
        verify(transferValidationStrategy).validate(any(), eq(TransferValidationPhase.POST_LOCK));
        verify(cardRepository).save(from);
        verify(cardRepository).save(to);
        assertEquals(new BigDecimal("74.50"), from.getBalance());
        assertEquals(new BigDecimal("55.50"), to.getBalance());
    }

    @Test
    void transferBetweenOwnCardsShouldThrowWhenCardNotFound() {
        when(cardRepository.findByIdWithOwnerForUpdate(1L)).thenReturn(Optional.empty());

        assertThrows(
                CardNotFoundException.class,
                () -> cardTransferHelper.transferBetweenOwnCards(5L, 1L, 2L, new BigDecimal("5"))
        );
    }
}
