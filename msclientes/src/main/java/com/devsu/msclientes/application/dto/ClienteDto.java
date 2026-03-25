package com.devsu.msclientes.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class ClienteDto {

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "El nombre es obligatorio")
        private String nombre;

        private String genero;

        @Min(value = 0, message = "La edad debe ser positiva")
        private Integer edad;

        @NotBlank(message = "La identificación es obligatoria")
        private String identificacion;

        private String direccion;

        private String telefono;

        @NotBlank(message = "El clienteId es obligatorio")
        private String clienteId;

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, message = "La contraseña debe tener mínimo 4 caracteres")
        private String contrasena;

        private Boolean estado = true;
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private Long id;
        private String nombre;
        private String genero;
        private Integer edad;
        private String identificacion;
        private String direccion;
        private String telefono;
        private String clienteId;
        private Boolean estado;
    }
}