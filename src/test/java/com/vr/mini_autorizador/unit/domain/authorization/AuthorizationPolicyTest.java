package com.vr.mini_autorizador.unit.domain.authorization;

import com.vr.mini_autorizador.domain.authorization.AuthorizationContext;
import com.vr.mini_autorizador.domain.authorization.AuthorizationDecision;
import com.vr.mini_autorizador.domain.authorization.AuthorizationPolicy;
import com.vr.mini_autorizador.domain.authorization.AuthorizationReason;
import com.vr.mini_autorizador.domain.authorization.rules.CardExistsRule;
import com.vr.mini_autorizador.domain.authorization.rules.PasswordMatchesRule;
import com.vr.mini_autorizador.domain.authorization.rules.SufficientBalanceRule;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.card.PasswordVerifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthorizationPolicyTest {
    private AuthorizationPolicy policy;
    private PasswordVerifier passwordVerifier;

    @BeforeEach
    void setUp() {
        policy = AuthorizationPolicy.of(List.of(
                new CardExistsRule(),
                new PasswordMatchesRule(),
                new SufficientBalanceRule()
        ));
        passwordVerifier = (rawPassword, passwordHash) -> Optional.ofNullable(rawPassword)
                .filter("1234"::equals)
                .map(value -> PasswordHash.of("hash123").equals(passwordHash))
                .orElse(false);
    }

    @Test
    void shouldDenyWhenCardMissing() {
        AuthorizationDecision decision = policy.evaluate(
                AuthorizationContext.of(Optional.empty(), "1234", Money.of(new BigDecimal("10.00")), passwordVerifier)
        );

        assertEquals(AuthorizationReason.CARTAO_INEXISTENTE, decision.getReason());
    }

    @Test
    void shouldDenyWhenPasswordInvalid() {
        Card card = Card.of(
                CardNumber.of("6549873025634501"),
                PasswordHash.of("hash123"),
                Money.of(new BigDecimal("10.00"))
        );

        AuthorizationDecision decision = policy.evaluate(
                AuthorizationContext.of(Optional.of(card), "9999", Money.of(new BigDecimal("10.00")), passwordVerifier)
        );

        assertEquals(AuthorizationReason.SENHA_INVALIDA, decision.getReason());
    }

    @Test
    void shouldDenyWhenBalanceInsufficient() {
        Card card = Card.of(
                CardNumber.of("6549873025634501"),
                PasswordHash.of("hash123"),
                Money.of(new BigDecimal("5.00"))
        );

        AuthorizationDecision decision = policy.evaluate(
                AuthorizationContext.of(Optional.of(card), "1234", Money.of(new BigDecimal("10.00")), passwordVerifier)
        );

        assertEquals(AuthorizationReason.SALDO_INSUFICIENTE, decision.getReason());
    }

    @Test
    void shouldApproveWhenAllValid() {
        Card card = Card.of(
                CardNumber.of("6549873025634501"),
                PasswordHash.of("hash123"),
                Money.of(new BigDecimal("20.00"))
        );

        AuthorizationDecision decision = policy.evaluate(
                AuthorizationContext.of(Optional.of(card), "1234", Money.of(new BigDecimal("10.00")), passwordVerifier)
        );

        assertEquals(AuthorizationReason.OK, decision.getReason());
    }
}