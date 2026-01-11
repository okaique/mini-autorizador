package com.vr.mini_autorizador.domain.card;

import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.Optional;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class CardFactory {
    private static final Money DEFAULT_BALANCE = Money.of(new BigDecimal("500.00"));

    private final PasswordHasher passwordHasher;
    private final Money initialBalance;

    public static CardFactory defaultFactory(PasswordHasher passwordHasher) {
        return CardFactory.of(passwordHasher, DEFAULT_BALANCE);
    }

    public static CardFactory of(PasswordHasher passwordHasher, Money initialBalance) {
        return new CardFactory(
                require(passwordHasher, "Hash de senha obrigatório"),
                require(initialBalance, "Saldo inicial obrigatório")
        );
    }

    public Card create(CardNumber number, String rawPassword) {
        PasswordHash passwordHash = passwordHasher.hash(requireRawPassword(rawPassword));
        return Card.of(require(number, "Número do cartão obrigatório"), passwordHash, initialBalance);
    }

    private static String requireRawPassword(String rawPassword) {
        return Optional.ofNullable(rawPassword)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElseThrow(() -> new InvariantViolationException("Senha obrigatória"));
    }

    private static <T> T require(T value, String message) {
        return Optional.ofNullable(value)
                .orElseThrow(() -> new InvariantViolationException(message));
    }
}