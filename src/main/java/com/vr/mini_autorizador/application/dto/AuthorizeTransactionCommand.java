package com.vr.mini_autorizador.application.dto;

import lombok.Value;

import java.math.BigDecimal;

@Value(staticConstructor = "of")
public class AuthorizeTransactionCommand {
    String cardNumber;
    String password;
    BigDecimal amount;
}