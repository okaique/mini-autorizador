package com.vr.mini_autorizador.infrastructure.persistence.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.vr.mini_autorizador.infrastructure.persistence.jpa.repository")
public class JpaConfig {
}
