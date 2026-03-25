package com.devsu.msclientes.application.service;

import com.devsu.msclientes.application.dto.ClienteDto;
import com.devsu.msclientes.application.mapper.ClienteMapper;
import com.devsu.msclientes.application.service.impl.ClienteServiceImpl;
import com.devsu.msclientes.domain.entity.Cliente;
import com.devsu.msclientes.domain.repository.ClienteRepository;
import com.devsu.msclientes.infrastructure.exception.ResourceAlreadyExistsException;
import com.devsu.msclientes.infrastructure.exception.ResourceNotFoundException;
import com.devsu.msclientes.infrastructure.messaging.ClienteEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService - Tests Unitarios")
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteMapper clienteMapper;

    @Mock
    private ClienteEventPublisher eventPublisher;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private ClienteDto.Request requestValido;
    private Cliente clienteEntidad;
    private ClienteDto.Response responseEsperado;

    @BeforeEach
    void setUp() {
        requestValido = ClienteDto.Request.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("calle prueba principal")
                .telefono("098254785")
                .clienteId("JoseLema")
                .contrasena("1234")
                .estado(true)
                .build();

        clienteEntidad = new Cliente();
        clienteEntidad.setId(1L);
        clienteEntidad.setNombre("Jose Lema");
        clienteEntidad.setIdentificacion("1234567890");
        clienteEntidad.setClienteId("JoseLema");
        clienteEntidad.setContrasena("1234");
        clienteEntidad.setEstado(true);

        responseEsperado = ClienteDto.Response.builder()
                .id(1L)
                .nombre("Jose Lema")
                .clienteId("JoseLema")
                .estado(true)
                .build();
    }

    @Test
    @DisplayName("crear() - debe crear cliente exitosamente y publicar evento")
    void crear_debeCrearClienteYPublicarEvento() {
        when(clienteRepository.existsByClienteId("JoseLema")).thenReturn(false);
        when(clienteRepository.existsByIdentificacion("1234567890")).thenReturn(false);
        when(clienteMapper.toEntity(requestValido)).thenReturn(clienteEntidad);
        when(clienteRepository.save(clienteEntidad)).thenReturn(clienteEntidad);
        when(clienteMapper.toResponse(clienteEntidad)).thenReturn(responseEsperado);

        ClienteDto.Response resultado = clienteService.crear(requestValido);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getClienteId()).isEqualTo("JoseLema");
        assertThat(resultado.getNombre()).isEqualTo("Jose Lema");
        verify(clienteRepository).save(clienteEntidad);
        verify(eventPublisher).publicarClienteCreado("JoseLema", "Jose Lema");
    }

    @Test
    @DisplayName("crear() - debe lanzar excepción si clienteId ya existe")
    void crear_debeLanzarExcepcionSiClienteIdDuplicado() {
        when(clienteRepository.existsByClienteId("JoseLema")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.crear(requestValido))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("JoseLema");

        verify(clienteRepository, never()).save(any());
        verify(eventPublisher, never()).publicarClienteCreado(any(), any());
    }

    @Test
    @DisplayName("crear() - debe lanzar excepción si identificación duplicada")
    void crear_debeLanzarExcepcionSiIdentificacionDuplicada() {
        when(clienteRepository.existsByClienteId("JoseLema")).thenReturn(false);
        when(clienteRepository.existsByIdentificacion("1234567890")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.crear(requestValido))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("1234567890");

        verify(clienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("listarTodos() - debe retornar lista de clientes")
    void listarTodos_debeRetornarListaDeClientes() {
        when(clienteRepository.findAll()).thenReturn(List.of(clienteEntidad));
        when(clienteMapper.toResponse(clienteEntidad)).thenReturn(responseEsperado);

        List<ClienteDto.Response> resultado = clienteService.listarTodos();

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getClienteId()).isEqualTo("JoseLema");
    }

    @Test
    @DisplayName("buscarPorClienteId() - debe retornar cliente existente")
    void buscarPorClienteId_debeRetornarCliente() {
        when(clienteRepository.findByClienteId("JoseLema"))
                .thenReturn(Optional.of(clienteEntidad));
        when(clienteMapper.toResponse(clienteEntidad)).thenReturn(responseEsperado);

        ClienteDto.Response resultado = clienteService.buscarPorClienteId("JoseLema");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getClienteId()).isEqualTo("JoseLema");
    }

    @Test
    @DisplayName("buscarPorClienteId() - debe lanzar excepción si no existe")
    void buscarPorClienteId_debeLanzarExcepcionSiNoExiste() {
        when(clienteRepository.findByClienteId("INEXISTENTE"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.buscarPorClienteId("INEXISTENTE"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("INEXISTENTE");
    }

    @Test
    @DisplayName("eliminar() - debe eliminar cliente existente")
    void eliminar_debeEliminarClienteExistente() {
        when(clienteRepository.findByClienteId("JoseLema"))
                .thenReturn(Optional.of(clienteEntidad));

        clienteService.eliminar("JoseLema");

        verify(clienteRepository).delete(clienteEntidad);
    }

    @Test
    @DisplayName("eliminar() - debe lanzar excepción si no existe")
    void eliminar_debeLanzarExcepcionSiNoExiste() {
        when(clienteRepository.findByClienteId("INEXISTENTE"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.eliminar("INEXISTENTE"))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(clienteRepository, never()).delete(any());
    }

    @Test
    @DisplayName("actualizarParcial() - debe actualizar solo campos enviados")
    void actualizarParcial_debeActualizarSoloCamposEnviados() {
        ClienteDto.Request patchRequest = new ClienteDto.Request();
        patchRequest.setEstado(false);

        when(clienteRepository.findByClienteId("JoseLema"))
                .thenReturn(Optional.of(clienteEntidad));
        when(clienteRepository.save(clienteEntidad)).thenReturn(clienteEntidad);
        when(clienteMapper.toResponse(clienteEntidad)).thenReturn(responseEsperado);

        clienteService.actualizarParcial("JoseLema", patchRequest);

        assertThat(clienteEntidad.getEstado()).isFalse();
        assertThat(clienteEntidad.getNombre()).isEqualTo("Jose Lema");
        verify(clienteRepository).save(clienteEntidad);
    }
}