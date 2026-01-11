package com.vr.mini_autorizador.unit.application.support;

import com.vr.mini_autorizador.application.port.out.TransactionLockPort;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;

import java.util.Optional;
import java.util.function.Supplier;

public class NoopTransactionLock implements TransactionLockPort {
    @Override
    public <T> T executeWithLock(CardNumber cardNumber, Supplier<T> action) {
        return Optional.ofNullable(action)
                .map(Supplier::get)
                .orElseThrow(() -> new InvariantViolationException("Ação obrigatória"));
    }
}