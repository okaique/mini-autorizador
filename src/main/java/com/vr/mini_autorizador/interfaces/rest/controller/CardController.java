package com.vr.mini_autorizador.interfaces.rest.controller;

import com.vr.mini_autorizador.application.dto.BalanceResult;
import com.vr.mini_autorizador.application.exception.CardAlreadyExistsException;
import com.vr.mini_autorizador.application.exception.CardNotFoundException;
import com.vr.mini_autorizador.application.port.in.CreateCardUseCase;
import com.vr.mini_autorizador.application.port.in.GetBalanceUseCase;
import com.vr.mini_autorizador.domain.card.CardNumber;
import com.vr.mini_autorizador.interfaces.rest.dto.CreateCardRequest;
import com.vr.mini_autorizador.interfaces.rest.dto.CreateCardResponse;
import com.vr.mini_autorizador.interfaces.rest.mapper.CardMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cartoes")
public class CardController {
    private final CreateCardUseCase createCardUseCase;
    private final GetBalanceUseCase getBalanceUseCase;
    private final CardMapper cardMapper;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CreateCardResponse> create(@Valid @RequestBody CreateCardRequest request) {
        try {
            createCardUseCase.execute(cardMapper.toCommand(request));
            return ResponseEntity.status(HttpStatus.CREATED).body(cardMapper.toResponse(request));
        } catch (CardAlreadyExistsException ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(cardMapper.toResponse(request));
        }
    }

    @GetMapping(value = "/{numeroCartao}", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getBalance(@PathVariable String numeroCartao) {
        try {
            BalanceResult result = getBalanceUseCase.execute(CardNumber.of(numeroCartao));
            return ResponseEntity.ok(result.getBalance().getAmount().toPlainString());
        } catch (CardNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}