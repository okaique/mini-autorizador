package com.vr.mini_autorizador.interfaces.rest.exception;

import com.vr.mini_autorizador.application.exception.CardAlreadyExistsException;
import com.vr.mini_autorizador.application.exception.CardNotFoundException;
import com.vr.mini_autorizador.domain.exception.InvariantViolationException;
import com.vr.mini_autorizador.interfaces.rest.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;

@RestControllerAdvice
public class RestExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = Optional.ofNullable(ex.getBindingResult().getFieldError())
                .map(FieldError::getDefaultMessage)
                .orElse("Requisição inválida");
        return ResponseEntity.badRequest().body(ErrorResponse.of(message));
    }

    @ExceptionHandler(InvariantViolationException.class)
    public ResponseEntity<ErrorResponse> handleInvariantViolation(InvariantViolationException ex) {
        return Optional.ofNullable(ex.getMessage())
                .map(ErrorResponse::of)
                .map(response -> ResponseEntity.badRequest().body(response))
                .orElseGet(() -> ResponseEntity.badRequest().body(ErrorResponse.of("Requisição inválida")));
    }

    @ExceptionHandler(CardNotFoundException.class)
    public ResponseEntity<Void> handleCardNotFound(CardNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @ExceptionHandler(CardAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleCardAlreadyExists(CardAlreadyExistsException ex) {
        return Optional.ofNullable(ex.getMessage())
                .map(ErrorResponse::of)
                .map(response -> ResponseEntity.unprocessableEntity().body(response))
                .orElseGet(() -> ResponseEntity.unprocessableEntity().body(ErrorResponse.of("Cartão já existe")));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ErrorResponse.of("Erro inesperado"));
    }
}