package com.vr.mini_autorizador.domain.exception;

public class InvariantViolationException extends DomainException {
    public InvariantViolationException(String message) {
        super(message);
    }
}