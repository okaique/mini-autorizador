package com.vr.mini_autorizador.domain.authorization;

import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.List;
import java.util.Optional;

@Getter
@EqualsAndHashCode
@ToString
public final class AuthorizationPolicy {
    private final List<AuthorizationRule> rules;

    private AuthorizationPolicy(List<AuthorizationRule> rules) {
        this.rules = List.copyOf(Optional.ofNullable(rules)
                .filter(items -> !items.isEmpty())
                .orElseThrow(() -> new InvariantViolationException("Regras de autorização obrigatórias")));
    }

    public static AuthorizationPolicy of(List<AuthorizationRule> rules) {
        return new AuthorizationPolicy(rules);
    }

    public AuthorizationDecision evaluate(AuthorizationContext context) {
        return rules.stream()
                .map(rule -> rule.evaluate(context))
                .flatMap(Optional::stream)
                .findFirst()
                .orElseGet(AuthorizationDecision::approved);
    }
}