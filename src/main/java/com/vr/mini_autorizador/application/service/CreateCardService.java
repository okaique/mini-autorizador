package com.vr.mini_autorizador.application.service;

import com.vr.mini_autorizador.application.dto.CreateCardCommand;
import com.vr.mini_autorizador.application.exception.CardAlreadyExistsException;
import com.vr.mini_autorizador.application.port.in.CreateCardUseCase;
import com.vr.mini_autorizador.application.port.out.CardRepositoryPort;
import com.vr.mini_autorizador.application.port.out.PasswordEncoderPort;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardFactory;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CreateCardService implements CreateCardUseCase {
    private final CardRepositoryPort repository;
    private final PasswordEncoderPort passwordEncoderPort;

    @Override
    public void execute(CreateCardCommand command) {
        CreateCardCommand safeCommand = require(command, "Comando obrigatório");
        CardNumber number = CardNumber.of(safeCommand.getCardNumber());
        repository.findByNumber(number)
                .ifPresent(card -> {
                    throw new CardAlreadyExistsException("Cartão já existe");
                });
        Card card = CardFactory.defaultFactory(passwordEncoderPort)
                .create(number, safeCommand.getPassword());
        repository.save(card);
    }

    private static <T> T require(T value, String message) {
        return Optional.ofNullable(value)
                .orElseThrow(() -> new InvariantViolationException(message));
    }
}
