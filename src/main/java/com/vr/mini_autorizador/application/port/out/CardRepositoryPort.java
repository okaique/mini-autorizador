package com.vr.mini_autorizador.application.port.out;

import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;

import java.util.Optional;

public interface CardRepositoryPort {
    Optional<Card> findByNumber(CardNumber number);

    Card save(Card card);
}