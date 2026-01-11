package com.vr.mini_autorizador.domain.authorization;

import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordVerifier;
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
    private final String rawPassword;
    private final Money amount;
    private final PasswordVerifier passwordVerifier;

    private AuthorizationContext(Optional<Card> card, String rawPassword, Money amount, PasswordVerifier passwordVerifier) {
        this.card = Optional.ofNullable(card).orElseGet(Optional::empty);
        this.rawPassword = requireRawPassword(rawPassword);
        this.amount = require(amount, "Valor obrigatório");
        this.passwordVerifier = require(passwordVerifier, "Verificador de senha obrigatório");
    }

    public static AuthorizationContext of(Optional<Card> card, String rawPassword, Money amount, PasswordVerifier passwordVerifier) {
        return new AuthorizationContext(card, rawPassword, amount, passwordVerifier);
    }

    private static <T> T require(T value, String message) {
        return Optional.ofNullable(value)
                .orElseThrow(() -> new InvariantViolationException(message));
    }

    private static String requireRawPassword(String rawPassword) {
        return Optional.ofNullable(rawPassword)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElseThrow(() -> new InvariantViolationException("Senha obrigatória"));
    }
}