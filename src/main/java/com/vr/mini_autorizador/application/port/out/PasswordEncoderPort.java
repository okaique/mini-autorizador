package com.vr.mini_autorizador.application.port.out;

import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.card.PasswordHasher;

public interface PasswordEncoderPort extends PasswordHasher {
    boolean matches(String rawPassword, PasswordHash passwordHash);
}