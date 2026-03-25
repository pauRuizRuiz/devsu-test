package com.devsu.mscuentas.application.service;

import com.devsu.mscuentas.application.dto.CuentaDto;

import java.util.List;

public interface CuentaService {
    CuentaDto.Response crear(CuentaDto.Request request);
    List<CuentaDto.Response> listarTodas();
    CuentaDto.Response buscarPorNumeroCuenta(String numeroCuenta);
    CuentaDto.Response actualizar(String numeroCuenta, CuentaDto.Request request);
    CuentaDto.Response actualizarParcial(String numeroCuenta, CuentaDto.Request request);
    void eliminar(String numeroCuenta);
}