package com.vr.mini_autorizador.application.port.out;

import com.vr.mini_autorizador.domain.card.CardNumber;

import java.util.function.Supplier;

public interface TransactionLockPort {
    <T> T executeWithLock(CardNumber cardNumber, Supplier<T> action);
}