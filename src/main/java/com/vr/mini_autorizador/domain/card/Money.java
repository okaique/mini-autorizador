package com.vr.mini_autorizador.domain.card;

import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Getter
@EqualsAndHashCode
public final class Money {
    private final BigDecimal amount;

    private Money(BigDecimal amount) {
        this.amount = amount;
    }

    public static Money of(BigDecimal rawAmount) {
        return new Money(normalize(rawAmount));
    }

    public Money plus(Money other) {
        return Money.of(amount.add(require(other).amount));
    }

    public Money minus(Money other) {
        return Money.of(amount.subtract(require(other).amount));
    }

    public boolean isGreaterOrEqual(Money other) {
        return amount.compareTo(require(other).amount) >= 0;
    }

    private static BigDecimal normalize(BigDecimal rawAmount) {
        return Optional.ofNullable(rawAmount)
                .map(value -> value.setScale(2, RoundingMode.HALF_UP))
                .filter(value -> value.signum() >= 0)
                .orElseThrow(() -> new InvariantViolationException("Valor monetário inválido"));
    }

    private static Money require(Money other) {
        return Optional.ofNullable(other)
                .orElseThrow(() -> new InvariantViolationException("Valor monetário inválido"));
    }

    @Override
    public String toString() {
        return amount.toPlainString();
    }
}