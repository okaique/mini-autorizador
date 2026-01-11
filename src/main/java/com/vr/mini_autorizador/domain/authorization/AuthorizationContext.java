package com.vr.mini_autorizador.domain.authorization;

import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Optional;

@Getter
@EqualsAndHashCode
@ToString
public final class AuthorizationContext {
    private final Optional<Card> card;
    private final PasswordHash passwordHash;
    private final Money amount;

    private AuthorizationContext(Optional<Card> card, PasswordHash passwordHash, Money amount) {
        this.card = Optional.ofNullable(card).orElseGet(Optional::empty);
        this.passwordHash = require(passwordHash, "Senha obrigatória");
        this.amount = require(amount, "Valor obrigatório");
    }

    public static AuthorizationContext of(Optional<Card> card, PasswordHash passwordHash, Money amount) {
        return new AuthorizationContext(card, passwordHash, amount);
    }

    private static <T> T require(T value, String message) {
        return Optional.ofNullable(value)
                .orElseThrow(() -> new InvariantViolationException(message));
    }
}