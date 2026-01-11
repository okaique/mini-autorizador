package com.vr.mini_autorizador.application.dto;

import com.vr.mini_autorizador.domain.card.Money;
import lombok.Value;

@Value(staticConstructor = "of")
public class BalanceResult {
    Money balance;
}