package com.vr.mini_autorizador.application.dto;

import lombok.Value;

@Value(staticConstructor = "of")
public class CreateCardCommand {
    String cardNumber;
    String password;
}