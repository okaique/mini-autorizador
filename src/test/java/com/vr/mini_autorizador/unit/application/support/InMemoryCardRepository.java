package com.vr.mini_autorizador.unit.application.support;

import com.vr.mini_autorizador.application.port.out.CardRepositoryPort;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryCardRepository implements CardRepositoryPort {
    private final Map<String, Card> cards = new HashMap<>();

    @Override
    public Optional<Card> findByNumber(CardNumber number) {
        return Optional.ofNullable(number)
                .map(CardNumber::getValue)
                .map(cards::get)
                .map(Optional::ofNullable)
                .orElseGet(Optional::empty);
    }

    @Override
    public Card save(Card card) {
        return Optional.ofNullable(card)
                .map(value -> {
                    cards.put(value.getNumber().getValue(), value);
                    return value;
                })
                .orElseThrow(() -> new InvariantViolationException("Cartão obrigatório"));
    }
}