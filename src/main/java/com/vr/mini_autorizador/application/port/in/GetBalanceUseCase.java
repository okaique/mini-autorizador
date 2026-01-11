package com.vr.mini_autorizador.application.port.in;

import com.vr.mini_autorizador.application.dto.BalanceResult;
import com.vr.mini_autorizador.domain.card.CardNumber;

public interface GetBalanceUseCase {
    BalanceResult execute(CardNumber cardNumber);
}