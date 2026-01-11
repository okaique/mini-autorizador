package com.vr.mini_autorizador.unit.domain;

import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.card.PasswordVerifier;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardTest {
    @Test
    void shouldDebitBalance() {
        Card card = Card.of(
                CardNumber.of("6549873025634501"),
                PasswordHash.of("hash123"),
                Money.of(new BigDecimal("10.00"))
        );

        Card debited = card.debit(Money.of(new BigDecimal("4.00")));

        assertEquals(new BigDecimal("6.00"), debited.getBalance().getAmount());
    }

    @Test
    void shouldRejectDebitWhenInsufficient() {
        Card card = Card.of(
                CardNumber.of("6549873025634501"),
                PasswordHash.of("hash123"),
                Money.of(new BigDecimal("3.00"))
        );

        assertThrows(InvariantViolationException.class, () -> card.debit(Money.of(new BigDecimal("10.00"))));
    }

    @Test
    void shouldMatchPasswordHash() {
        PasswordHash hash = PasswordHash.of("hash123");
        Card card = Card.of(
                CardNumber.of("6549873025634501"),
                hash,
                Money.of(new BigDecimal("10.00"))
        );

        PasswordVerifier verifier = (rawPassword, passwordHash) -> "1234".equals(rawPassword)
                && PasswordHash.of("hash123").equals(passwordHash);

        assertTrue(card.matchesPassword("1234", verifier));
    }
}