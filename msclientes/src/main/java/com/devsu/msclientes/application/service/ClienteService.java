package com.devsu.msclientes.application.service;

import com.devsu.msclientes.application.dto.ClienteDto;

import java.util.List;

public interface ClienteService {

    ClienteDto.Response crear(ClienteDto.Request request);

    List<ClienteDto.Response> listarTodos();

    ClienteDto.Response buscarPorClienteId(String clienteId);

    ClienteDto.Response actualizar(String clienteId, ClienteDto.Request request);

    ClienteDto.Response actualizarParcial(String clienteId, ClienteDto.Request request);

    void eliminar(String clienteId);
}