package com.vr.mini_autorizador.domain.card;

import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.Optional;

@Getter
@EqualsAndHashCode
public final class PasswordHash {
    private final String value;

    private PasswordHash(String value) {
        this.value = value;
    }

    public static PasswordHash of(String rawHash) {
        return new PasswordHash(validate(rawHash));
    }

    private static String validate(String rawHash) {
        return Optional.ofNullable(rawHash)
                .map(String::trim)
                .filter(hash -> !hash.isEmpty())
                .orElseThrow(() -> new InvariantViolationException("Hash de senha inválido"));
    }

    @Override
    public String toString() {
        return value;
    }
}