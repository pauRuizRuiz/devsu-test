package com.devsu.mscuentas.application.mapper;

import com.devsu.mscuentas.application.dto.CuentaDto;
import com.devsu.mscuentas.domain.entity.Cuenta;
import org.springframework.stereotype.Component;

@Component
public class CuentaMapper {

    public Cuenta toEntity(CuentaDto.Request request) {
        return Cuenta.builder()
                .numeroCuenta(request.getNumeroCuenta())
                .tipoCuenta(request.getTipoCuenta())
                .saldoInicial(request.getSaldoInicial())
                .estado(request.getEstado() != null ? request.getEstado() : true)
                .clienteId(request.getClienteId())
                .build();
    }

    public CuentaDto.Response toResponse(Cuenta cuenta) {
        return CuentaDto.Response.builder()
                .id(cuenta.getId())
                .numeroCuenta(cuenta.getNumeroCuenta())
                .tipoCuenta(cuenta.getTipoCuenta())
                .saldoInicial(cuenta.getSaldoInicial())
                .estado(cuenta.getEstado())
                .clienteId(cuenta.getClienteId())
                .build();
    }

    public void updateEntity(Cuenta cuenta, CuentaDto.Request request) {
        cuenta.setTipoCuenta(request.getTipoCuenta());
        cuenta.setSaldoInicial(request.getSaldoInicial());
        if (request.getEstado() != null) cuenta.setEstado(request.getEstado());
        if (request.getClienteId() != null) cuenta.setClienteId(request.getClienteId());
    }
}