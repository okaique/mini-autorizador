package com.vr.mini_autorizador.application.service;

import com.vr.mini_autorizador.application.dto.AuthorizeTransactionCommand;
import com.vr.mini_autorizador.application.port.in.AuthorizeTransactionUseCase;
import com.vr.mini_autorizador.application.port.out.CardRepositoryPort;
import com.vr.mini_autorizador.application.port.out.PasswordEncoderPort;
import com.vr.mini_autorizador.application.port.out.TransactionLockPort;
import com.vr.mini_autorizador.domain.authorization.AuthorizationContext;
import com.vr.mini_autorizador.domain.authorization.AuthorizationDecision;
import com.vr.mini_autorizador.domain.authorization.AuthorizationPolicy;
import com.vr.mini_autorizador.domain.authorization.rules.CardExistsRule;
import com.vr.mini_autorizador.domain.authorization.rules.PasswordMatchesRule;
import com.vr.mini_autorizador.domain.authorization.rules.SufficientBalanceRule;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class AuthorizeTransactionService implements AuthorizeTransactionUseCase {
    private final CardRepositoryPort repository;
    private final PasswordEncoderPort passwordEncoderPort;
    private final TransactionLockPort transactionLockPort;

    @Override
    public AuthorizationDecision execute(AuthorizeTransactionCommand command) {
        AuthorizeTransactionCommand safeCommand = require(command, "Comando obrigatório");
        CardNumber number = CardNumber.of(safeCommand.getCardNumber());
        Money amount = Money.of(safeCommand.getAmount());
        return withCardNumber(number, () ->
                transactionLockPort.executeWithLock(number, () -> authorize(number, safeCommand.getPassword(), amount)));
    }

    private AuthorizationDecision authorize(CardNumber number, String rawPassword, Money amount) {
        AuthorizationPolicy policy = AuthorizationPolicy.of(List.of(
                new CardExistsRule(),
                new PasswordMatchesRule(),
                new SufficientBalanceRule()
        ));
        Optional<Card> card = repository.findByNumber(number);
        AuthorizationDecision decision = policy.evaluate(
                AuthorizationContext.of(card, rawPassword, amount, passwordEncoderPort)
        );
        return Optional.of(decision)
                .filter(AuthorizationDecision::isApproved)
                .map(approved -> card
                        .map(existing -> existing.debit(amount))
                        .map(repository::save)
                        .map(saved -> approved)
                        .orElse(approved))
                .orElse(decision);
    }

    private AuthorizationDecision withCardNumber(CardNumber number, Supplier<AuthorizationDecision> action) {
        String value = require(number, "Número do cartão obrigatório").getValue();
        MDC.put("cardNumber", value);
        try {
            return require(action, "Ação obrigatória").get();
        } finally {
            MDC.remove("cardNumber");
        }
    }

    private static <T> T require(T value, String message) {
        return Optional.ofNullable(value)
                .orElseThrow(() -> new InvariantViolationException(message));
    }
}