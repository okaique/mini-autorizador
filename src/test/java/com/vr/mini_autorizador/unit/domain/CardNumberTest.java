package com.vr.mini_autorizador.unit.domain;

import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CardNumberTest {
    @Test
    void shouldCreateCardNumber() {
        CardNumber number = CardNumber.of("6549873025634501");

        assertEquals("6549873025634501", number.getValue());
    }

    @Test
    void shouldRejectInvalidCardNumber() {
        assertThrows(InvariantViolationException.class, () -> CardNumber.of("123"));
    }
}