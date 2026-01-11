package com.vr.mini_autorizador.interfaces.rest.dto;

import lombok.Value;

@Value(staticConstructor = "of")
public class CreateCardResponse {
    String numeroCartao;
    String senha;
}