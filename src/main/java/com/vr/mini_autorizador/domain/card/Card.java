package com.vr.mini_autorizador.domain.card;

import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.Optional;

@Getter
@EqualsAndHashCode
public final class Card {
    private final CardNumber number;
    private final PasswordHash passwordHash;
    private final Money balance;

    private Card(CardNumber number, PasswordHash passwordHash, Money balance) {
        this.number = require(number, "Número do cartão obrigatório");
        this.passwordHash = require(passwordHash, "Senha obrigatória");
        this.balance = require(balance, "Saldo obrigatório");
    }

    public static Card of(CardNumber number, PasswordHash passwordHash, Money balance) {
        return new Card(number, passwordHash, balance);
    }

    public Card debit(Money amount) {
        Money nextBalance = balance.minus(require(amount, "Valor inválido"));
        return new Card(number, passwordHash, nextBalance);
    }

    public boolean matchesPassword(PasswordHash candidateHash) {
        return passwordHash.equals(require(candidateHash, "Hash de senha inválido"));
    }

    public boolean matchesPassword(String rawPassword, PasswordVerifier verifier) {
        String password = Optional.ofNullable(rawPassword)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElseThrow(() -> new InvariantViolationException("Senha obrigatória"));
        PasswordVerifier safeVerifier = require(verifier, "Verificador de senha obrigatório");
        return safeVerifier.matches(password, passwordHash);
    }

    private static <T> T require(T value, String message) {
        return Optional.ofNullable(value)
                .orElseThrow(() -> new InvariantViolationException(message));
    }
}