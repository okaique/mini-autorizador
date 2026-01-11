package com.vr.mini_autorizador.interfaces.rest.controller;

import com.vr.mini_autorizador.application.port.in.AuthorizeTransactionUseCase;
import com.vr.mini_autorizador.domain.authorization.AuthorizationDecision;
import com.vr.mini_autorizador.interfaces.rest.dto.AuthorizeTransactionRequest;
import com.vr.mini_autorizador.interfaces.rest.mapper.TransactionMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transacoes")
public class TransactionController {
    private final AuthorizeTransactionUseCase authorizeTransactionUseCase;
    private final TransactionMapper transactionMapper;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> authorize(@Valid @RequestBody AuthorizeTransactionRequest request) {
        AuthorizationDecision decision = authorizeTransactionUseCase.execute(transactionMapper.toCommand(request));
        return Optional.of(decision)
                .filter(AuthorizationDecision::isApproved)
                .map(approved -> ResponseEntity.status(HttpStatus.CREATED).body("OK"))
                .orElseGet(() -> ResponseEntity.unprocessableEntity().body(decision.getReason().name()));
    }
}