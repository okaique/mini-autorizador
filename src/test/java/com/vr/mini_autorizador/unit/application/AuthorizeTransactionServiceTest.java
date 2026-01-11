package com.vr.mini_autorizador.unit.application;

import com.vr.mini_autorizador.application.dto.AuthorizeTransactionCommand;
import com.vr.mini_autorizador.application.service.AuthorizeTransactionService;
import com.vr.mini_autorizador.domain.authorization.AuthorizationDecision;
import com.vr.mini_autorizador.domain.authorization.AuthorizationReason;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.unit.application.support.FakePasswordEncoder;
import com.vr.mini_autorizador.unit.application.support.InMemoryCardRepository;
import com.vr.mini_autorizador.unit.application.support.NoopTransactionLock;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthorizeTransactionServiceTest {
    private static final String CARD_NUMBER = "6549873025634501";

    @Test
    void shouldDenyWhenCardMissing() {
        TestContext context = TestContext.defaultContext();

        AuthorizationDecision decision = context.service.execute(command("1234", "10.00"));

        assertEquals(AuthorizationReason.CARTAO_INEXISTENTE, decision.getReason());
    }

    @Test
    void shouldDenyWhenPasswordInvalid() {
        TestContext context = TestContext.defaultContext();
        context.repository.save(cardWithBalance("10.00"));

        AuthorizationDecision decision = context.service.execute(command("9999", "10.00"));

        assertEquals(AuthorizationReason.SENHA_INVALIDA, decision.getReason());
    }

    @Test
    void shouldDenyWhenBalanceInsufficient() {
        TestContext context = TestContext.defaultContext();
        context.repository.save(cardWithBalance("5.00"));

        AuthorizationDecision decision = context.service.execute(command("1234", "10.00"));

        assertEquals(AuthorizationReason.SALDO_INSUFICIENTE, decision.getReason());
    }

    @Test
    void shouldApproveAndDebitBalance() {
        TestContext context = TestContext.defaultContext();
        context.repository.save(cardWithBalance("20.00"));

        AuthorizationDecision decision = context.service.execute(command("1234", "10.00"));
        BigDecimal balance = context.repository.findByNumber(CardNumber.of(CARD_NUMBER))
                .map(card -> card.getBalance().getAmount())
                .orElseThrow(() -> new AssertionError("Cartão não encontrado"));

        assertEquals(AuthorizationReason.OK, decision.getReason());
        assertEquals(new BigDecimal("10.00"), balance);
    }

    private static AuthorizeTransactionCommand command(String password, String amount) {
        return AuthorizeTransactionCommand.of(CARD_NUMBER, password, new BigDecimal(amount));
    }

    private static Card cardWithBalance(String balance) {
        return Card.of(
                CardNumber.of(CARD_NUMBER),
                PasswordHash.of("hash:1234"),
                Money.of(new BigDecimal(balance))
        );
    }

    @RequiredArgsConstructor
    private static class TestContext {
        private final InMemoryCardRepository repository;
        private final FakePasswordEncoder passwordEncoder;
        private final NoopTransactionLock lock;
        private final AuthorizeTransactionService service;

        private static TestContext defaultContext() {
            InMemoryCardRepository repository = new InMemoryCardRepository();
            FakePasswordEncoder passwordEncoder = new FakePasswordEncoder();
            NoopTransactionLock lock = new NoopTransactionLock();
            return new TestContext(repository, passwordEncoder, lock,
                    new AuthorizeTransactionService(repository, passwordEncoder, lock));
        }
    }
}