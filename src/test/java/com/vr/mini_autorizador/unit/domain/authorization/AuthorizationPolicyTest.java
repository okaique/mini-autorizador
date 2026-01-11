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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthorizationPolicyTest {
    private AuthorizationPolicy policy;

    @BeforeEach
    void setUp() {
        policy = AuthorizationPolicy.of(List.of(
                new CardExistsRule(),
                new PasswordMatchesRule(),
                new SufficientBalanceRule()
        ));
    }

    @Test
    void shouldDenyWhenCardMissing() {
        AuthorizationDecision decision = policy.evaluate(
                AuthorizationContext.of(Optional.empty(), PasswordHash.of("hash123"), Money.of(new BigDecimal("10.00")))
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
                AuthorizationContext.of(Optional.of(card), PasswordHash.of("hash999"), Money.of(new BigDecimal("10.00")))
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
                AuthorizationContext.of(Optional.of(card), PasswordHash.of("hash123"), Money.of(new BigDecimal("10.00")))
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
                AuthorizationContext.of(Optional.of(card), PasswordHash.of("hash123"), Money.of(new BigDecimal("10.00")))
        );

        assertEquals(AuthorizationReason.OK, decision.getReason());
    }
}