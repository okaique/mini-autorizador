package com.vr.mini_autorizador.infrastructure.lock.adapter;

import com.vr.mini_autorizador.application.port.out.TransactionLockPort;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Supplier;

@Component
public class NoopTransactionLockAdapter implements TransactionLockPort {
    @Override
    public <T> T executeWithLock(CardNumber cardNumber, Supplier<T> action) {
        return Optional.ofNullable(action)
                .map(Supplier::get)
                .orElseThrow(() -> new InvariantViolationException("Acao obrigatoria"));
    }
}
