package com.devsu.msclientes.infrastructure.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbit.exchange}")
    private String exchange;

    @Value("${app.rabbit.routing-key}")
    private String routingKey;

    public void publicarClienteCreado(String clienteId, String nombre) {
        Map<String, String> evento = Map.of(
                "event", "CLIENTE_CREADO",
                "clienteId", clienteId,
                "nombre", nombre
        );
        rabbitTemplate.convertAndSend(exchange, routingKey, evento);
        log.info("Evento CLIENTE_CREADO publicado: clienteId={}", clienteId);
    }
}