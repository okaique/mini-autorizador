package com.vr.mini_autorizador.application.port.in;

import com.vr.mini_autorizador.application.dto.CreateCardCommand;

public interface CreateCardUseCase {
    void execute(CreateCardCommand command);
}