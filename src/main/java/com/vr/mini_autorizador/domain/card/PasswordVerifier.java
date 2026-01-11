package com.vr.mini_autorizador.domain.card;

@FunctionalInterface
public interface PasswordVerifier {
    boolean matches(String rawPassword, PasswordHash passwordHash);
}