package com.vr.mini_autorizador.unit.domain;

import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordHashTest {
    @Test
    void shouldCreatePasswordHash() {
        PasswordHash hash = PasswordHash.of("hash123");

        assertEquals("hash123", hash.getValue());
    }

    @Test
    void shouldRejectBlankPasswordHash() {
        assertThrows(InvariantViolationException.class, () -> PasswordHash.of(" "));
    }
}