package com.vr.mini_autorizador.domain.card;

@FunctionalInterface
public interface PasswordHasher {
    PasswordHash hash(String rawPassword);
}