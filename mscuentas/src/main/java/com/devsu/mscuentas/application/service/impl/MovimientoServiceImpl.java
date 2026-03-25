package com.devsu.mscuentas.application.service.impl;

import com.devsu.mscuentas.application.dto.MovimientoDto;
import com.devsu.mscuentas.application.mapper.MovimientoMapper;
import com.devsu.mscuentas.application.service.MovimientoService;
import com.devsu.mscuentas.domain.entity.Cuenta;
import com.devsu.mscuentas.domain.entity.Movimiento;
import com.devsu.mscuentas.domain.repository.CuentaRepository;
import com.devsu.mscuentas.domain.repository.MovimientoRepository;
import com.devsu.mscuentas.infrastructure.exception.ResourceNotFoundException;
import com.devsu.mscuentas.infrastructure.exception.SaldoInsuficienteException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;
    private final MovimientoMapper movimientoMapper;

    @Override
    @Transactional
    public MovimientoDto.Response registrar(MovimientoDto.Request request) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(request.getNumeroCuenta())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cuenta no encontrada: " + request.getNumeroCuenta()));

        BigDecimal valorReal = calcularValorReal(request.getTipoMovimiento(), request.getValor());
        BigDecimal saldoResultante = cuenta.getSaldoInicial().add(valorReal);

        if (saldoResultante.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoInsuficienteException("Saldo no disponible");
        }

        cuenta.setSaldoInicial(saldoResultante);
        cuentaRepository.save(cuenta);

        Movimiento movimiento = Movimiento.builder()
                .fecha(request.getFecha() != null ? request.getFecha() : LocalDate.now())
                .tipoMovimiento(request.getTipoMovimiento())
                .valor(valorReal)
                .saldo(saldoResultante)
                .cuenta(cuenta)
                .build();

        Movimiento saved = movimientoRepository.save(movimiento);
        log.info("Movimiento registrado: cuenta={}, valor={}, saldo={}",
                cuenta.getNumeroCuenta(), valorReal, saldoResultante);
        return movimientoMapper.toResponse(saved);
    }

    private BigDecimal calcularValorReal(String tipoMovimiento, BigDecimal valor) {
        if ("Retiro".equalsIgnoreCase(tipoMovimiento)) {
            return valor.negate();
        }
        return valor.abs();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoDto.Response> listarTodos() {
        return movimientoRepository.findAll().stream()
                .map(movimientoMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoDto.Response buscarPorId(Long id) {
        return movimientoRepository.findById(id)
                .map(movimientoMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimiento no encontrado: " + id));
    }

    @Override
    @Transactional
    public MovimientoDto.Response actualizar(Long id, MovimientoDto.Request request) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimiento no encontrado: " + id));
        movimiento.setFecha(request.getFecha() != null ? request.getFecha() : movimiento.getFecha());
        movimiento.setTipoMovimiento(request.getTipoMovimiento());
        movimiento.setValor(request.getValor());
        return movimientoMapper.toResponse(movimientoRepository.save(movimiento));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Movimiento no encontrado: " + id));
        movimientoRepository.delete(movimiento);
        log.info("Movimiento eliminado: id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoDto.ReporteItem> generarReporte(
            String clienteId, LocalDate fechaInicio, LocalDate fechaFin) {
        return movimientoRepository
                .findReporteByClienteIdAndFechas(clienteId, fechaInicio, fechaFin)
                .stream()
                .map(m -> MovimientoDto.ReporteItem.builder()
                        .fecha(m.getFecha())
                        .cliente(clienteId)
                        .numeroCuenta(m.getCuenta().getNumeroCuenta())
                        .tipo(m.getCuenta().getTipoCuenta())
                        .saldoInicial(m.getCuenta().getSaldoInicial())
                        .estado(m.getCuenta().getEstado())
                        .movimiento(m.getValor())
                        .saldoDisponible(m.getSaldo())
                        .build())
                .toList();
    }
}