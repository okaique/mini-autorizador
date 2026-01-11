package com.vr.mini_autorizador.infrastructure.lock.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LockConfig {
    public static TransactionTemplate requiresNewTemplate(PlatformTransactionManager transactionManager) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return template;
    }
}