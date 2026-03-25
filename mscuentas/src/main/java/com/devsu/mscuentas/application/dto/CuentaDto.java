package com.devsu.mscuentas.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

public class CuentaDto {

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "El número de cuenta es obligatorio")
        private String numeroCuenta;

        @NotBlank(message = "El tipo de cuenta es obligatorio")
        private String tipoCuenta;

        @NotNull(message = "El saldo inicial es obligatorio")
        @DecimalMin(value = "0.0", message = "El saldo inicial no puede ser negativo")
        private BigDecimal saldoInicial;

        private Boolean estado = true;

        @NotBlank(message = "El clienteId es obligatorio")
        private String clienteId;
    }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Response {
        private Long id;
        private String numeroCuenta;
        private String tipoCuenta;
        private BigDecimal saldoInicial;
        private Boolean estado;
        private String clienteId;
    }
}