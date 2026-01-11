package com.vr.mini_autorizador.application.port.in;

import com.vr.mini_autorizador.application.dto.AuthorizeTransactionCommand;
import com.vr.mini_autorizador.domain.authorization.AuthorizationDecision;

public interface AuthorizeTransactionUseCase {
    AuthorizationDecision execute(AuthorizeTransactionCommand command);
}