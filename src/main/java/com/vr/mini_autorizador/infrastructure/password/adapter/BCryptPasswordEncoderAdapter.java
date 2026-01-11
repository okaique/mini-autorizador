package com.vr.mini_autorizador.infrastructure.password.adapter;

import com.vr.mini_autorizador.application.port.out.PasswordEncoderPort;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class BCryptPasswordEncoderAdapter implements PasswordEncoderPort {
    private final BCryptPasswordEncoder encoder;

    @Override
    public PasswordHash hash(String rawPassword) {
        return Optional.ofNullable(rawPassword)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(encoder::encode)
                .map(PasswordHash::of)
                .orElseThrow(() -> new InvariantViolationException("Senha obrigatória"));
    }

    @Override
    public boolean matches(String rawPassword, PasswordHash passwordHash) {
        String password = Optional.ofNullable(rawPassword)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .orElseThrow(() -> new InvariantViolationException("Senha obrigatória"));
        String hash = Optional.ofNullable(passwordHash)
                .map(PasswordHash::getValue)
                .orElseThrow(() -> new InvariantViolationException("Hash de senha obrigatório"));
        return encoder.matches(password, hash);
    }
}