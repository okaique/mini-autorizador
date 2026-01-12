package com.vr.mini_autorizador.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CardControllerIT {
    private static final ObjectMapper MAPPER = new ObjectMapper();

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

    @Test
    void shouldReturnNotFoundWhenCardMissing() {
        RestClientResponseException notFound = assertThrows(RestClientResponseException.class,
                () -> client.get()
                        .uri("/cartoes/{numeroCartao}", "9999999999999999")
                        .retrieve()
                        .toEntity(String.class));
        assertEquals(HttpStatus.NOT_FOUND.value(), notFound.getStatusCode().value());
    }

    @Test
    void shouldReturnUnprocessableEntityWhenCardAlreadyExists() {
        CreateCardPayload payload = CreateCardPayload.of("6549873025634501", "1234");
        ResponseEntity<Map> createResponse = client.post()
                .uri("/cartoes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .toEntity(Map.class);
        assertEquals(HttpStatus.CREATED, createResponse.getStatusCode());

        RestClientResponseException alreadyExists = assertThrows(RestClientResponseException.class,
                () -> client.post()
                        .uri("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .retrieve()
                        .toEntity(Map.class));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY.value(), alreadyExists.getStatusCode().value());
        Map<String, String> body = readMap(alreadyExists.getResponseBodyAsString());
        assertEquals(
                Map.of("numeroCartao", payload.getNumeroCartao(), "senha", payload.getSenha()),
                body
        );
    }

    @Test
    void shouldRequireAuthForCardEndpoints() {
        RestClient unauthenticated = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .build();
        CreateCardPayload payload = CreateCardPayload.of("6549873025634501", "1234");

        RestClientResponseException unauthorizedCreate = assertThrows(RestClientResponseException.class,
                () -> unauthenticated.post()
                        .uri("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .retrieve()
                        .toEntity(Map.class));
        assertEquals(HttpStatus.UNAUTHORIZED.value(), unauthorizedCreate.getStatusCode().value());

        RestClientResponseException unauthorizedBalance = assertThrows(RestClientResponseException.class,
                () -> unauthenticated.get()
                        .uri("/cartoes/{numeroCartao}", payload.getNumeroCartao())
                        .retrieve()
                        .toEntity(String.class));
        assertEquals(HttpStatus.UNAUTHORIZED.value(), unauthorizedBalance.getStatusCode().value());
    }

    @Test
    void shouldRejectWrongCredentialsForCardEndpoints() {
        RestClient wrongCredentials = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .defaultHeaders(headers -> headers.setBasicAuth("username", "wrong"))
                .build();
        CreateCardPayload payload = CreateCardPayload.of("6549873025634501", "1234");

        RestClientResponseException unauthorizedCreate = assertThrows(RestClientResponseException.class,
                () -> wrongCredentials.post()
                        .uri("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .retrieve()
                        .toEntity(Map.class));
        assertEquals(HttpStatus.UNAUTHORIZED.value(), unauthorizedCreate.getStatusCode().value());

        RestClientResponseException unauthorizedBalance = assertThrows(RestClientResponseException.class,
                () -> wrongCredentials.get()
                        .uri("/cartoes/{numeroCartao}", payload.getNumeroCartao())
                        .retrieve()
                        .toEntity(String.class));
        assertEquals(HttpStatus.UNAUTHORIZED.value(), unauthorizedBalance.getStatusCode().value());
    }

    @Test
    void shouldReturnBadRequestWhenCreateCardInvalidPayload() {
        CreateCardPayload payload = CreateCardPayload.of("123", "12");
        RestClientResponseException badRequest = assertThrows(RestClientResponseException.class,
                () -> client.post()
                        .uri("/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(payload)
                        .retrieve()
                        .toEntity(String.class));
        assertEquals(HttpStatus.BAD_REQUEST.value(), badRequest.getStatusCode().value());
        assertTrue(badRequest.getResponseBodyAsString().contains("\"message\""));
    }

    private static Map<String, String> readMap(String body) {
        try {
            return MAPPER.readValue(body, new TypeReference<Map<String, String>>() {});
        } catch (Exception ex) {
            throw new IllegalStateException("Invalid json: " + body, ex);
        }
    }

    @Value(staticConstructor = "of")
    private static class CreateCardPayload {
        String numeroCartao;
        String senha;
    }
}