package com.vr.mini_autorizador.application.port.out;

import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.card.PasswordHasher;
import com.vr.mini_autorizador.domain.card.PasswordVerifier;

public interface PasswordEncoderPort extends PasswordHasher, PasswordVerifier {
    boolean matches(String rawPassword, PasswordHash passwordHash);
}