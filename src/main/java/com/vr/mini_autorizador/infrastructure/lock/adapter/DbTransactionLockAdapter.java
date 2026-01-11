package com.vr.mini_autorizador.infrastructure.lock.adapter;

import com.vr.mini_autorizador.application.port.out.TransactionLockPort;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import com.vr.mini_autorizador.infrastructure.lock.config.LockConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Optional;
import java.util.function.Supplier;

@Component
@RequiredArgsConstructor
public class DbTransactionLockAdapter implements TransactionLockPort {
    private final PlatformTransactionManager transactionManager;

    @Value("${app.lock.retry:3}")
    private int maxAttempts;

    @Override
    public <T> T executeWithLock(CardNumber cardNumber, Supplier<T> action) {
        TransactionTemplate template = LockConfig.requiresNewTemplate(transactionManager);
        require(cardNumber, "Número do cartão obrigatório");
        return executeWithRetry(template, action, maxAttempts);
    }

    private <T> T executeWithRetry(TransactionTemplate template, Supplier<T> action, int remaining) {
        Supplier<T> safeAction = require(action, "Ação obrigatória");
        try {
            return Optional.ofNullable(template.execute(status -> safeAction.get()))
                    .orElseThrow(() -> new InvariantViolationException("Ação obrigatória"));
        } catch (OptimisticLockingFailureException ex) {
            return Optional.of(remaining)
                    .filter(value -> value > 1)
                    .map(value -> executeWithRetry(template, action, value - 1))
                    .orElseThrow(() -> new InvariantViolationException("Falha de concorrencia"));
        }
    }

    private static <T> T require(T value, String message) {
        return Optional.ofNullable(value)
                .orElseThrow(() -> new InvariantViolationException(message));
    }
}