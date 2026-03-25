package com.devsu.msclientes.infrastructure.rest;

import com.devsu.msclientes.application.dto.ClienteDto;
import com.devsu.msclientes.application.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<ClienteDto.Response> crear(@Valid @RequestBody ClienteDto.Request request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.crear(request));
    }

    @GetMapping
    public ResponseEntity<List<ClienteDto.Response>> listarTodos() {
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    @GetMapping("/{clienteId}")
    public ResponseEntity<ClienteDto.Response> buscarPorClienteId(@PathVariable String clienteId) {
        return ResponseEntity.ok(clienteService.buscarPorClienteId(clienteId));
    }

    @PutMapping("/{clienteId}")
    public ResponseEntity<ClienteDto.Response> actualizar(
            @PathVariable String clienteId,
            @Valid @RequestBody ClienteDto.Request request) {
        return ResponseEntity.ok(clienteService.actualizar(clienteId, request));
    }

    @PatchMapping("/{clienteId}")
    public ResponseEntity<ClienteDto.Response> actualizarParcial(
            @PathVariable String clienteId,
            @RequestBody ClienteDto.Request request) {
        return ResponseEntity.ok(clienteService.actualizarParcial(clienteId, request));
    }

    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Void> eliminar(@PathVariable String clienteId) {
        clienteService.eliminar(clienteId);
        return ResponseEntity.noContent().build();
    }
}