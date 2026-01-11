package com.vr.mini_autorizador.domain.authorization.rules;

import com.vr.mini_autorizador.domain.authorization.AuthorizationContext;
import com.vr.mini_autorizador.domain.authorization.AuthorizationDecision;
import com.vr.mini_autorizador.domain.authorization.AuthorizationReason;
import com.vr.mini_autorizador.domain.authorization.AuthorizationRule;

import java.util.Optional;

public class PasswordMatchesRule implements AuthorizationRule {
    @Override
    public Optional<AuthorizationDecision> evaluate(AuthorizationContext context) {
        return context.getCard()
                .flatMap(card -> Optional.of(!card.matchesPassword(context.getRawPassword(), context.getPasswordVerifier()))
                        .filter(Boolean.TRUE::equals)
                        .map(ignored -> AuthorizationDecision.denied(AuthorizationReason.SENHA_INVALIDA)));
    }
}