package com.devsu.msclientes.application.service.impl;

import com.devsu.msclientes.application.dto.ClienteDto;
import com.devsu.msclientes.application.mapper.ClienteMapper;
import com.devsu.msclientes.application.service.ClienteService;
import com.devsu.msclientes.domain.entity.Cliente;
import com.devsu.msclientes.domain.repository.ClienteRepository;
import com.devsu.msclientes.infrastructure.exception.ResourceAlreadyExistsException;
import com.devsu.msclientes.infrastructure.exception.ResourceNotFoundException;
import com.devsu.msclientes.infrastructure.messaging.ClienteEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;
    private final ClienteEventPublisher eventPublisher;

    @Override
    @Transactional
    public ClienteDto.Response crear(ClienteDto.Request request) {
        if (clienteRepository.existsByClienteId(request.getClienteId())) {
            throw new ResourceAlreadyExistsException(
                    "Ya existe un cliente con clienteId: " + request.getClienteId());
        }
        if (clienteRepository.existsByIdentificacion(request.getIdentificacion())) {
            throw new ResourceAlreadyExistsException(
                    "Ya existe un cliente con identificación: " + request.getIdentificacion());
        }
        Cliente cliente = clienteMapper.toEntity(request);
        Cliente saved = clienteRepository.save(cliente);
        eventPublisher.publicarClienteCreado(saved.getClienteId(), saved.getNombre());
        log.info("Cliente creado: clienteId={}", saved.getClienteId());
        return clienteMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDto.Response> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteDto.Response buscarPorClienteId(String clienteId) {
        return clienteRepository.findByClienteId(clienteId)
                .map(clienteMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con clienteId: " + clienteId));
    }

    @Override
    @Transactional
    public ClienteDto.Response actualizar(String clienteId, ClienteDto.Request request) {
        Cliente cliente = clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con clienteId: " + clienteId));
        clienteMapper.updateEntity(cliente, request);
        Cliente updated = clienteRepository.save(cliente);
        log.info("Cliente actualizado (PUT): clienteId={}", clienteId);
        return clienteMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public ClienteDto.Response actualizarParcial(String clienteId, ClienteDto.Request request) {
        Cliente cliente = clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con clienteId: " + clienteId));
        if (request.getNombre() != null) cliente.setNombre(request.getNombre());
        if (request.getGenero() != null) cliente.setGenero(request.getGenero());
        if (request.getEdad() != null) cliente.setEdad(request.getEdad());
        if (request.getIdentificacion() != null) cliente.setIdentificacion(request.getIdentificacion());
        if (request.getDireccion() != null) cliente.setDireccion(request.getDireccion());
        if (request.getTelefono() != null) cliente.setTelefono(request.getTelefono());
        if (request.getContrasena() != null && !request.getContrasena().isBlank()) {
            cliente.setContrasena(request.getContrasena());
        }
        if (request.getEstado() != null) cliente.setEstado(request.getEstado());
        Cliente updated = clienteRepository.save(cliente);
        log.info("Cliente actualizado (PATCH): clienteId={}", clienteId);
        return clienteMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void eliminar(String clienteId) {
        Cliente cliente = clienteRepository.findByClienteId(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con clienteId: " + clienteId));
        clienteRepository.delete(cliente);
        log.info("Cliente eliminado: clienteId={}", clienteId);
    }
}