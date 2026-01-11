package com.vr.mini_autorizador.domain.authorization;

public enum AuthorizationReason {
    OK,
    SALDO_INSUFICIENTE,
    SENHA_INVALIDA,
    CARTAO_INEXISTENTE;

    public boolean isApproved() {
        return this == OK;
    }

    public boolean isDenied() {
        return !isApproved();
    }
}