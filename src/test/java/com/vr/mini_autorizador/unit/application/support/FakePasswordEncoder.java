package com.vr.mini_autorizador.unit.application.support;

import com.vr.mini_autorizador.application.port.out.PasswordEncoderPort;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;

import java.util.Optional;

public class FakePasswordEncoder implements PasswordEncoderPort {
    @Override
    public PasswordHash hash(String rawPassword) {
        return Optional.ofNullable(rawPassword)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(value -> PasswordHash.of("hash:" + value))
                .orElseThrow(() -> new InvariantViolationException("Senha obrigatória"));
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash passwordHash) {
        return Optional.ofNullable(rawPassword)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(value -> PasswordHash.of("hash:" + value).equals(passwordHash))
                .orElseThrow(() -> new InvariantViolationException("Senha obrigatória"));
    }
}