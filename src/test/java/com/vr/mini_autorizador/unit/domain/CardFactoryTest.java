package com.vr.mini_autorizador.unit.domain;

import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardFactory;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.card.PasswordHasher;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CardFactoryTest {
    @Test
    void shouldCreateCardWithDefaultBalance() {
        PasswordHasher hasher = rawPassword -> PasswordHash.of("hash:" + rawPassword);
        CardFactory factory = CardFactory.defaultFactory(hasher);

        Card card = factory.create(CardNumber.of("6549873025634501"), "1234");

        assertEquals(new BigDecimal("500.00"), card.getBalance().getAmount());
        assertEquals(PasswordHash.of("hash:1234"), card.getPasswordHash());
    }

    @Test
    void shouldRejectBlankPassword() {
        PasswordHasher hasher = rawPassword -> PasswordHash.of("hash:" + rawPassword);
        CardFactory factory = CardFactory.defaultFactory(hasher);

        assertThrows(InvariantViolationException.class, () -> factory.create(CardNumber.of("6549873025634501"), " "));
    }
}