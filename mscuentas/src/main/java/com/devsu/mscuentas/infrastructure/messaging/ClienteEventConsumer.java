package com.devsu.mscuentas.infrastructure.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Consumer  escucha eventos de ms-clientes.
 * Se usa @QueueBinding para que ms-cuentas declare la cola y el exchange
 * automáticamente si no existen, evitando el error NOT_FOUND al arrancar.
 */
@Slf4j
@Component
public class ClienteEventConsumer {

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "clientes.queue", durable = "true"),
            exchange = @Exchange(value = "clientes.exchange", type = "direct"),
            key = "clientes.routing-key"
    ))
    public void consumirEventoCliente(Map<String, String> evento) {
        String tipoEvento = evento.get("event");
        String clienteId = evento.get("clienteId");
        String nombre = evento.get("nombre");

        log.info("Evento recibido: tipo={}, clienteId={}, nombre={}",
                tipoEvento, clienteId, nombre);

        if ("CLIENTE_CREADO".equals(tipoEvento)) {
            log.info("Cliente disponible en ms-cuentas: clienteId={}", clienteId);
        }
    }
}