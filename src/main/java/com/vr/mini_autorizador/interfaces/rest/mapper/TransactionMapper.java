package com.vr.mini_autorizador.interfaces.rest.mapper;

import com.vr.mini_autorizador.application.dto.AuthorizeTransactionCommand;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import com.vr.mini_autorizador.interfaces.rest.dto.AuthorizeTransactionRequest;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class TransactionMapper {
    public AuthorizeTransactionCommand toCommand(AuthorizeTransactionRequest request) {
        return Optional.ofNullable(request)
                .map(payload -> AuthorizeTransactionCommand.of(
                        payload.getNumeroCartao(),
                        payload.getSenhaCartao(),
                        payload.getValor()
                ))
                .orElseThrow(() -> new InvariantViolationException("Requisição obrigatória"));
    }
}