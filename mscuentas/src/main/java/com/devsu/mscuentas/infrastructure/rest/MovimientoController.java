package com.devsu.mscuentas.infrastructure.rest;

import com.devsu.mscuentas.application.dto.MovimientoDto;
import com.devsu.mscuentas.application.service.MovimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {

    private final MovimientoService movimientoService;

    @PostMapping
    public ResponseEntity<MovimientoDto.Response> registrar(
            @Valid @RequestBody MovimientoDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimientoService.registrar(request));
    }

    @GetMapping
    public ResponseEntity<List<MovimientoDto.Response>> listarTodos() {
        return ResponseEntity.ok(movimientoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoDto.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(movimientoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoDto.Response> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoDto.Request request) {
        return ResponseEntity.ok(movimientoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        movimientoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}