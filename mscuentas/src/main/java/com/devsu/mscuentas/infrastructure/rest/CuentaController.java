package com.devsu.mscuentas.infrastructure.rest;

import com.devsu.mscuentas.application.dto.CuentaDto;
import com.devsu.mscuentas.application.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @PostMapping
    public ResponseEntity<CuentaDto.Response> crear(
            @Valid @RequestBody CuentaDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cuentaService.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<CuentaDto.Response>> listarTodas() {
        return ResponseEntity.ok(cuentaService.listarTodas());
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaDto.Response> buscarPorNumeroCuenta(
            @PathVariable String numeroCuenta) {
        return ResponseEntity.ok(cuentaService.buscarPorNumeroCuenta(numeroCuenta));
    }

    @PutMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaDto.Response> actualizar(
            @PathVariable String numeroCuenta,
            @Valid @RequestBody CuentaDto.Request request) {
        return ResponseEntity.ok(cuentaService.actualizar(numeroCuenta, request));
    }

    @PatchMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaDto.Response> actualizarParcial(
            @PathVariable String numeroCuenta,
            @RequestBody CuentaDto.Request request) {
        return ResponseEntity.ok(cuentaService.actualizarParcial(numeroCuenta, request));
    }

    @DeleteMapping("/{numeroCuenta}")
    public ResponseEntity<Void> eliminar(@PathVariable String numeroCuenta) {
        cuentaService.eliminar(numeroCuenta);
        return ResponseEntity.noContent().build();
    }
}