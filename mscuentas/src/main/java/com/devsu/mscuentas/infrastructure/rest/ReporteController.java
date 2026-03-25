package com.devsu.mscuentas.infrastructure.rest;

import com.devsu.mscuentas.application.dto.MovimientoDto;
import com.devsu.mscuentas.application.service.MovimientoService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * F4: Endpoint de reportes.
 * GET /reportes?fechaInicio=2022-01-01&fechaFin=2022-12-31&clienteId=JOSE001
 */
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final MovimientoService movimientoService;

    @GetMapping
    public ResponseEntity<List<MovimientoDto.ReporteItem>> generarReporte(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            @RequestParam String clienteId) {
        return ResponseEntity.ok(
                movimientoService.generarReporte(clienteId, fechaInicio, fechaFin));
    }
}