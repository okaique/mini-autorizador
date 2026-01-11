package com.vr.mini_autorizador.unit.domain;

import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {
    @Test
    void shouldNormalizeScale() {
        Money money = Money.of(new BigDecimal("10"));

        assertEquals(new BigDecimal("10.00"), money.getAmount());
    }

    @Test
    void shouldRejectNegativeMoney() {
        assertThrows(InvariantViolationException.class, () -> Money.of(new BigDecimal("-1.00")));
    }

    @Test
    void shouldRejectSubtractionBelowZero() {
        Money current = Money.of(new BigDecimal("5.00"));
        Money amount = Money.of(new BigDecimal("10.00"));

        assertThrows(InvariantViolationException.class, () -> current.minus(amount));
    }
}