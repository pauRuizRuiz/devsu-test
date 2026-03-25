package com.devsu.mscuentas.application.service;

import com.devsu.mscuentas.application.dto.MovimientoDto;

import java.time.LocalDate;
import java.util.List;

public interface MovimientoService {
    MovimientoDto.Response registrar(MovimientoDto.Request request);
    List<MovimientoDto.Response> listarTodos();
    MovimientoDto.Response buscarPorId(Long id);
    MovimientoDto.Response actualizar(Long id, MovimientoDto.Request request);
    void eliminar(Long id);
    List<MovimientoDto.ReporteItem> generarReporte(
            String clienteId, LocalDate fechaInicio, LocalDate fechaFin);
}