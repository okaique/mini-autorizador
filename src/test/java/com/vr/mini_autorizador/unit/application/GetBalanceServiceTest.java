package com.vr.mini_autorizador.unit.application;

import com.vr.mini_autorizador.application.dto.BalanceResult;
import com.vr.mini_autorizador.application.exception.CardNotFoundException;
import com.vr.mini_autorizador.application.service.GetBalanceService;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.unit.application.support.InMemoryCardRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetBalanceServiceTest {
    @Test
    void shouldReturnBalanceForExistingCard() {
        InMemoryCardRepository repository = new InMemoryCardRepository();
        repository.save(Card.of(
                CardNumber.of("6549873025634501"),
                PasswordHash.of("hash:1234"),
                Money.of(new BigDecimal("500.00"))
        ));
        GetBalanceService service = new GetBalanceService(repository);

        BalanceResult result = service.execute(CardNumber.of("6549873025634501"));

        assertEquals(new BigDecimal("500.00"), result.getBalance().getAmount());
    }

    @Test
    void shouldThrowWhenCardMissing() {
        GetBalanceService service = new GetBalanceService(new InMemoryCardRepository());

        assertThrows(CardNotFoundException.class,
                () -> service.execute(CardNumber.of("6549873025634501")));
    }
}