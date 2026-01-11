package com.vr.mini_autorizador.unit.application;

import com.vr.mini_autorizador.application.dto.CreateCardCommand;
import com.vr.mini_autorizador.application.exception.CardAlreadyExistsException;
import com.vr.mini_autorizador.application.service.CreateCardService;
import com.vr.mini_autorizador.domain.card.Card;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.domain.card.Money;
import com.vr.mini_autorizador.domain.card.PasswordHash;
import com.vr.mini_autorizador.unit.application.support.FakePasswordEncoder;
import com.vr.mini_autorizador.unit.application.support.InMemoryCardRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateCardServiceTest {
    @Test
    void shouldCreateNewCard() {
        InMemoryCardRepository repository = new InMemoryCardRepository();
        CreateCardService service = new CreateCardService(repository, new FakePasswordEncoder());

        service.execute(CreateCardCommand.of("6549873025634501", "1234"));

        assertTrue(repository.findByNumber(CardNumber.of("6549873025634501")).isPresent());
    }

    @Test
    void shouldRejectDuplicateCard() {
        InMemoryCardRepository repository = new InMemoryCardRepository();
        CreateCardService service = new CreateCardService(repository, new FakePasswordEncoder());
        repository.save(Card.of(
                CardNumber.of("6549873025634501"),
                PasswordHash.of("hash:1234"),
                Money.of(new BigDecimal("500.00"))
        ));

        assertThrows(CardAlreadyExistsException.class,
                () -> service.execute(CreateCardCommand.of("6549873025634501", "1234")));
    }
}