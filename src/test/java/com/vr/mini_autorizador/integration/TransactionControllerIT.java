package com.vr.mini_autorizador.integration;

import com.vr.mini_autorizador.infrastructure.persistence.jpa.repository.CardJpaRepository;
import lombok.Value;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransactionControllerIT {
    @LocalServerPort
    private int port;

    @Autowired
    private CardJpaRepository repository;

    private RestClient client;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        client = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultHeaders(headers -> headers.setBasicAuth("username", "password"))
                .build();
    }

    @Test
    void shouldExecuteBankFlow() {
        CreateCardPayload card = CreateCardPayload.of("6549873025634501", "1234");
        createCard(card);

        IntStream.range(0, 2)
                .forEach(value -> {
                    ResponseEntity<String> response = authorize(card.getNumeroCartao(), card.getSenha(), "250.00");
                    assertEquals(HttpStatus.CREATED, response.getStatusCode());
                    assertEquals("OK", response.getBody());
                });

        RestClientResponseException insufficient = assertThrows(RestClientResponseException.class,
                () -> authorize(card.getNumeroCartao(), card.getSenha(), "10.00"));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), insufficient.getStatusCode().value());
        assertEquals("SALDO_INSUFICIENTE", insufficient.getResponseBodyAsString().trim());

        CreateCardPayload passwordCard = CreateCardPayload.of("6549873025634502", "4321");
        createCard(passwordCard);

        RestClientResponseException invalidPassword = assertThrows(RestClientResponseException.class,
                () -> authorize(passwordCard.getNumeroCartao(), "9999", "10.00"));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), invalidPassword.getStatusCode().value());
        assertEquals("SENHA_INVALIDA", invalidPassword.getResponseBodyAsString().trim());

        RestClientResponseException missingCard = assertThrows(RestClientResponseException.class,
                () -> authorize("9999999999999999", "1234", "10.00"));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), missingCard.getStatusCode().value());
        assertEquals("CARTAO_INEXISTENTE", missingCard.getResponseBodyAsString().trim());
    }

    private void createCard(CreateCardPayload payload) {
        ResponseEntity<String> response = client.post()
                .uri("/cartoes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toEntity(String.class);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    private ResponseEntity<String> authorize(String numeroCartao, String senha, String valor) {
        AuthorizeTransactionPayload payload = AuthorizeTransactionPayload.of(
                numeroCartao,
                senha,
                new BigDecimal(valor)
        );
        return client.post()
                .uri("/transacoes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toEntity(String.class);
    }

    @Value(staticConstructor = "of")
    private static class CreateCardPayload {
        String numeroCartao;
        String senha;
    }

    @Value(staticConstructor = "of")
    private static class AuthorizeTransactionPayload {
        String numeroCartao;
        String senhaCartao;
        BigDecimal valor;
    }
}