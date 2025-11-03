package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "*") // Permitir CORS desde cualquier origen
public class OrderController {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    /**
     * Simula la recepción de un pedido[cite: 53].
     */
    @PostMapping("/order")
    public String createOrder(@RequestBody OrderRequest request) {

        OrderMessage message = new OrderMessage(
                UUID.randomUUID(),
                request.getDetails(),
                Instant.now()
        );

        // Logging requerido [cite: 62]
        log.info("[Thread: {}] Publicando mensaje. PedidoId: {}, Timestamp: {}",
                Thread.currentThread().getName(),
                message.getPedidoId(),
                message.getTimestamp());

        // Publica el mensaje en el exchange 'order-exchange'
        // RabbitMQ se encargará de enrutarlo a las colas (payment y email) [cite: 55]
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                "", // Routing key (no necesaria para Fanout)
                message
        );

        return "Pedido " + message.getPedidoId() + " recibido y en procesamiento.";
    }

    /**
     * Health check endpoint para verificar que el servidor está activo
     */
    @GetMapping("/")
    public String home() {
        return "BikeStore API - Sistema de pedidos asíncrono está funcionando";
    }

    // Clase DTO simple para la solicitud REST
    static class OrderRequest {
        private String details;
        public String getDetails() { return details; }
        public void setDetails(String details) { this.details = details; }
    }
}