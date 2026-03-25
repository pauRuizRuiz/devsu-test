package com.devsu.mscuentas.application.service;

import com.devsu.mscuentas.application.dto.MovimientoDto;
import com.devsu.mscuentas.application.mapper.MovimientoMapper;
import com.devsu.mscuentas.application.service.impl.MovimientoServiceImpl;
import com.devsu.mscuentas.domain.entity.Cuenta;
import com.devsu.mscuentas.domain.entity.Movimiento;
import com.devsu.mscuentas.domain.repository.CuentaRepository;
import com.devsu.mscuentas.domain.repository.MovimientoRepository;
import com.devsu.mscuentas.infrastructure.exception.ResourceNotFoundException;
import com.devsu.mscuentas.infrastructure.exception.SaldoInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MovimientoService - Tests Unitarios")
class MovimientoServiceTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private MovimientoMapper movimientoMapper;

    @InjectMocks
    private MovimientoServiceImpl movimientoService;

    private Cuenta cuentaConSaldo;
    private Cuenta cuentaSinSaldo;

    @BeforeEach
    void setUp() {
        cuentaConSaldo = Cuenta.builder()
                .id(1L)
                .numeroCuenta("478758")
                .tipoCuenta("Ahorros")
                .saldoInicial(new BigDecimal("2000.00"))
                .estado(true)
                .clienteId("JoseLema")
                .build();

        cuentaSinSaldo = Cuenta.builder()
                .id(2L)
                .numeroCuenta("495878")
                .tipoCuenta("Ahorros")
                .saldoInicial(BigDecimal.ZERO)
                .estado(true)
                .clienteId("JuanOsorio")
                .build();
    }

    @Test
    @DisplayName("registrar() - depósito debe sumar al saldo correctamente")
    void registrar_depositoDebeSumarSaldo() {
        MovimientoDto.Request request = MovimientoDto.Request.builder()
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("500.00"))
                .numeroCuenta("478758")
                .fecha(LocalDate.now())
                .build();

        Movimiento movimientoGuardado = Movimiento.builder()
                .id(1L)
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("500.00"))
                .saldo(new BigDecimal("2500.00"))
                .fecha(LocalDate.now())
                .cuenta(cuentaConSaldo)
                .build();

        MovimientoDto.Response responseEsperado = MovimientoDto.Response.builder()
                .id(1L)
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("500.00"))
                .saldo(new BigDecimal("2500.00"))
                .build();

        when(cuentaRepository.findByNumeroCuenta("478758"))
                .thenReturn(Optional.of(cuentaConSaldo));
        when(movimientoRepository.save(any())).thenReturn(movimientoGuardado);
        when(movimientoMapper.toResponse(movimientoGuardado)).thenReturn(responseEsperado);

        MovimientoDto.Response resultado = movimientoService.registrar(request);

        assertThat(resultado.getSaldo()).isEqualByComparingTo("2500.00");
        assertThat(cuentaConSaldo.getSaldoInicial()).isEqualByComparingTo("2500.00");
        verify(cuentaRepository).save(cuentaConSaldo);
        verify(movimientoRepository).save(any());
    }

    @Test
    @DisplayName("registrar() - retiro debe restar al saldo correctamente")
    void registrar_retiroDebeRestarSaldo() {
        MovimientoDto.Request request = MovimientoDto.Request.builder()
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("575.00"))
                .numeroCuenta("478758")
                .fecha(LocalDate.now())
                .build();

        Movimiento movimientoGuardado = Movimiento.builder()
                .id(1L)
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-575.00"))
                .saldo(new BigDecimal("1425.00"))
                .fecha(LocalDate.now())
                .cuenta(cuentaConSaldo)
                .build();

        MovimientoDto.Response responseEsperado = MovimientoDto.Response.builder()
                .id(1L)
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("-575.00"))
                .saldo(new BigDecimal("1425.00"))
                .build();

        when(cuentaRepository.findByNumeroCuenta("478758"))
                .thenReturn(Optional.of(cuentaConSaldo));
        when(movimientoRepository.save(any())).thenReturn(movimientoGuardado);
        when(movimientoMapper.toResponse(movimientoGuardado)).thenReturn(responseEsperado);

        MovimientoDto.Response resultado = movimientoService.registrar(request);

        assertThat(resultado.getSaldo()).isEqualByComparingTo("1425.00");
        assertThat(cuentaConSaldo.getSaldoInicial()).isEqualByComparingTo("1425.00");
    }

    @Test
    @DisplayName("registrar() - F3: debe lanzar SaldoInsuficienteException")
    void registrar_debeLanzarExcepcionSaldoInsuficiente() {
        MovimientoDto.Request request = MovimientoDto.Request.builder()
                .tipoMovimiento("Retiro")
                .valor(new BigDecimal("100.00"))
                .numeroCuenta("495878")
                .fecha(LocalDate.now())
                .build();

        when(cuentaRepository.findByNumeroCuenta("495878"))
                .thenReturn(Optional.of(cuentaSinSaldo));

        assertThatThrownBy(() -> movimientoService.registrar(request))
                .isInstanceOf(SaldoInsuficienteException.class)
                .hasMessage("Saldo no disponible");

        verify(movimientoRepository, never()).save(any());
        verify(cuentaRepository, never()).save(any());
    }

    @Test
    @DisplayName("registrar() - debe lanzar excepción si cuenta no existe")
    void registrar_debeLanzarExcepcionSiCuentaNoExiste() {
        MovimientoDto.Request request = MovimientoDto.Request.builder()
                .tipoMovimiento("Deposito")
                .valor(new BigDecimal("100.00"))
                .numeroCuenta("999999")
                .fecha(LocalDate.now())
                .build();

        when(cuentaRepository.findByNumeroCuenta("999999"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> movimientoService.registrar(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999999");
    }

    @Test
    @DisplayName("buscarPorId() - debe lanzar excepción si no existe")
    void buscarPorId_debeLanzarExcepcionSiNoExiste() {
        when(movimientoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movimientoService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}