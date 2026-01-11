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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CardControllerIT {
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
    void shouldCreateCardAndReturnBalance() {
        CreateCardPayload payload = CreateCardPayload.of("6549873025634501", "1234");
        ResponseEntity<Map> createResponse = client.post()
                .uri("/cartoes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toEntity(Map.class);

        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());
        assertEquals(
                Map.of("numeroCartao", payload.getNumeroCartao(), "senha", payload.getSenha()),
                createResponse.getBody()
        );

        ResponseEntity<String> balanceResponse = client.get()
                .uri("/cartoes/{numeroCartao}", payload.getNumeroCartao())
                .retrieve()
                .toEntity(String.class);

        assertEquals(HttpStatus.OK, balanceResponse.getStatusCode());
        assertEquals("500.00", balanceResponse.getBody());
    }

    @Value(staticConstructor = "of")
    private static class CreateCardPayload {
        String numeroCartao;
        String senha;
    }
}