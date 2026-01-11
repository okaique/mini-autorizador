package com.vr.mini_autorizador.infrastructure.persistence.jpa.adapter;

import com.vr.mini_autorizador.application.port.out.CardRepositoryPort;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import com.vr.mini_autorizador.infrastructure.persistence.jpa.entity.CardEntity;
import com.vr.mini_autorizador.infrastructure.persistence.jpa.repository.CardJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CardRepositoryAdapter implements CardRepositoryPort {
    private final CardJpaRepository repository;

    @Override
    public Optional<Card> findByNumber(CardNumber number) {
        return Optional.ofNullable(number)
                .map(CardNumber::getValue)
                .flatMap(repository::findByCardNumber)
                .map(CardRepositoryAdapter::toDomain);
    }

    @Override
    public Card save(Card card) {
        return Optional.ofNullable(card)
                .map(input -> Optional.ofNullable(input.getNumber())
                        .map(CardNumber::getValue)
                        .map(number -> repository.findByCardNumber(number)
                                .map(existing -> toEntity(input, Optional.of(existing)))
                                .orElseGet(() -> toEntity(input, Optional.empty())))
                        .orElseThrow(() -> new InvariantViolationException("Cartão obrigatório")))
                .map(repository::save)
                .map(CardRepositoryAdapter::toDomain)
                .orElseThrow(() -> new InvariantViolationException("Cartão obrigatório"));
    }

    private static CardEntity toEntity(Card card, Optional<CardEntity> existing) {
        CardEntity.CardEntityBuilder builder = CardEntity.builder()
                .cardNumber(card.getNumber().getValue())
                .passwordHash(card.getPasswordHash().getValue())
                .balance(card.getBalance().getAmount());
        return existing
                .map(entity -> builder.id(entity.getId()).version(entity.getVersion()).build())
                .orElseGet(builder::build);
    }

    private static Card toDomain(CardEntity entity) {
        return Optional.ofNullable(entity)
                .map(cardEntity -> Card.of(
                        CardNumber.of(cardEntity.getCardNumber()),
                        PasswordHash.of(cardEntity.getPasswordHash()),
                        Money.of(cardEntity.getBalance())
                ))
                .orElseThrow(() -> new InvariantViolationException("Cartão obrigatório"));
    }
}