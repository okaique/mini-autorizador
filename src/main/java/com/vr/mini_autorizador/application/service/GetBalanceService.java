package com.vr.mini_autorizador.application.service;

import com.vr.mini_autorizador.application.dto.BalanceResult;
import com.vr.mini_autorizador.application.exception.CardNotFoundException;
import com.vr.mini_autorizador.application.port.in.GetBalanceUseCase;
import com.vr.mini_autorizador.application.port.out.CardRepositoryPort;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetBalanceService implements GetBalanceUseCase {
    private final CardRepositoryPort repository;

    @Override
    public BalanceResult execute(CardNumber cardNumber) {
        CardNumber number = Optional.ofNullable(cardNumber)
                .orElseThrow(() -> new InvariantViolationException("Número do cartão obrigatório"));
        return repository.findByNumber(number)
                .map(card -> BalanceResult.of(card.getBalance()))
                .orElseThrow(() -> new CardNotFoundException("Cartão não encontrado"));
    }
}
