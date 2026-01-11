package com.vr.mini_autorizador.domain.card;

import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.Optional;
import java.util.regex.Pattern;

@Getter
@EqualsAndHashCode
public final class CardNumber {
    private static final Pattern VALID_PATTERN = Pattern.compile("\\d{16}");

    private final String value;

    private CardNumber(String value) {
        this.value = value;
    }

    public static CardNumber of(String raw) {
        return new CardNumber(validate(raw));
    }

    private static String validate(String raw) {
        return Optional.ofNullable(raw)
                .map(String::trim)
                .filter(VALID_PATTERN.asMatchPredicate())
                .orElseThrow(() -> new InvariantViolationException("Número do cartão inválido"));
    }

    @Override
    public String toString() {
        return value;
    }
}