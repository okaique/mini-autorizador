package com.vr.mini_autorizador.interfaces.rest.mapper;

import com.vr.mini_autorizador.application.dto.CreateCardCommand;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import com.vr.mini_autorizador.interfaces.rest.dto.CreateCardRequest;
import com.vr.mini_autorizador.interfaces.rest.dto.CreateCardResponse;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class CardMapper {
    public CreateCardCommand toCommand(CreateCardRequest request) {
        return Optional.ofNullable(request)
                .map(payload -> CreateCardCommand.of(payload.getNumeroCartao(), payload.getSenha()))
                .orElseThrow(() -> new InvariantViolationException("Requisição obrigatória"));
    }

    public CreateCardResponse toResponse(CreateCardRequest request) {
        return Optional.ofNullable(request)
                .map(payload -> CreateCardResponse.of(payload.getNumeroCartao(), payload.getSenha()))
                .orElseThrow(() -> new InvariantViolationException("Requisição obrigatória"));
    }
}