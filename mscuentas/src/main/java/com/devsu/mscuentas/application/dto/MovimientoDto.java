package com.devsu.mscuentas.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MovimientoDto {

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Request {

        private LocalDate fecha;

        @NotBlank(message = "El tipo de movimiento es obligatorio")
        private String tipoMovimiento;

        @NotNull(message = "El valor es obligatorio")
        @DecimalMin(value = "0.01", message = "El valor debe ser mayor a 0")
        private BigDecimal valor;

        @NotBlank(message = "El número de cuenta es obligatorio")
        private String numeroCuenta;
    }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Response {
        private Long id;
        private LocalDate fecha;
        private String tipoMovimiento;
        private BigDecimal valor;
        private BigDecimal saldo;
        private String numeroCuenta;
    }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ReporteItem {
        private LocalDate fecha;
        private String cliente;
        private String numeroCuenta;
        private String tipo;
        private BigDecimal saldoInicial;
        private Boolean estado;
        private BigDecimal movimiento;
        private BigDecimal saldoDisponible;
    }
}