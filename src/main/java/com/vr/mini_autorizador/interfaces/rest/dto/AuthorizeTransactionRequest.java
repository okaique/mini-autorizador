package com.vr.mini_autorizador.interfaces.rest.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorizeTransactionRequest {
    @NotBlank(message = "Número do cartão obrigatorio")
    @Pattern(regexp = "\\d{16}", message = "Nímero do cartão inválido")
    private String numeroCartao;

    @NotBlank(message = "Senha obrigatoria")
    @Pattern(regexp = "\\d{4}", message = "Senha inválida")
    private String senhaCartao;

    @NotNull(message = "Valor obrigatorio")
    @DecimalMin(value = "0.01", message = "Valor inválido")
    private BigDecimal valor;
}