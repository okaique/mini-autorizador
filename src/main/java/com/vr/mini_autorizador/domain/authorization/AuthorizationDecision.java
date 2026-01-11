package com.vr.mini_autorizador.domain.authorization;

import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Optional;

@Getter
@EqualsAndHashCode
@ToString
public final class AuthorizationDecision {
    private final AuthorizationReason reason;

    private AuthorizationDecision(AuthorizationReason reason) {
        this.reason = requireReason(reason);
    }

    public static AuthorizationDecision approved() {
        return new AuthorizationDecision(AuthorizationReason.OK);
    }

    public static AuthorizationDecision denied(AuthorizationReason reason) {
        return new AuthorizationDecision(reason);
    }

    public boolean isApproved() {
        return AuthorizationReason.OK.equals(reason);
    }

    public boolean isDenied() {
        return !isApproved();
    }

    private static AuthorizationReason requireReason(AuthorizationReason reason) {
        return Optional.ofNullable(reason)
                .orElseThrow(() -> new InvariantViolationException("Motivo de autorização obrigatório"));
    }
}