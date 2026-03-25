package com.devsu.mscuentas.application.mapper;

import com.devsu.mscuentas.application.dto.MovimientoDto;
import com.devsu.mscuentas.domain.entity.Movimiento;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapper {

    public MovimientoDto.Response toResponse(Movimiento movimiento) {
        return MovimientoDto.Response.builder()
                .id(movimiento.getId())
                .fecha(movimiento.getFecha())
                .tipoMovimiento(movimiento.getTipoMovimiento())
                .valor(movimiento.getValor())
                .saldo(movimiento.getSaldo())
                .numeroCuenta(movimiento.getCuenta().getNumeroCuenta())
                .build();
    }
}