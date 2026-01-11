package com.vr.mini_autorizador.interfaces.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCardRequest {
    @NotBlank(message = "Número do cartão obrigatório")
    @Pattern(regexp = "\\d{16}", message = "Numero do cartão inválido")
    private String numeroCartao;

    @NotBlank(message = "Senha obrigatória")
    @Pattern(regexp = "\\d{4}", message = "Senha inválida")
    private String senha;
}