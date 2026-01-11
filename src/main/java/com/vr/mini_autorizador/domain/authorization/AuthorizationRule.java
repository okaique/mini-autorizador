package com.vr.mini_autorizador.domain.authorization;

import java.util.Optional;

public interface AuthorizationRule {
    Optional<AuthorizationDecision> evaluate(AuthorizationContext context);
}