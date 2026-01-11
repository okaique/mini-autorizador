package com.vr.mini_autorizador.infrastructure.persistence.jpa.repository;

import com.vr.mini_autorizador.infrastructure.persistence.jpa.entity.CardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CardJpaRepository extends JpaRepository<CardEntity, Long> {
    Optional<CardEntity> findByCardNumber(String cardNumber);
}