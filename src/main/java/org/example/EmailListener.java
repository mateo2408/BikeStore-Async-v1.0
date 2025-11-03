package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EmailListener {

    private static final Logger log = LoggerFactory.getLogger(EmailListener.class);

    /**
     * Consume de la 'email-queue'.
     * Recibirá dos mensajes por pedido exitoso:
     * 1. El original (status=PENDING)
     * 2. El re-publicado por PaymentWorker (status=PAID)
     */
    @RabbitListener(queues = RabbitMQConfig.EMAIL_QUEUE)
    public void handleEmail(OrderMessage message) {
        // Logging requerido [cite: 62]
        log.info("[Thread: {}] Mensaje de email recibido. PedidoId: {}, Status: {}, Timestamp: {}",
                Thread.currentThread().getName(),
                message.getPedidoId(),
                message.getPaymentStatus(),
                message.getTimestamp());

        // Solo procede si el estado es PAID
        if ("PAID".equals(message.getPaymentStatus())) {

            log.info(">>> Enviando correo de confirmación de pago para PedidoId: {}...",
                    message.getPedidoId());

            // Simulación de envío de correo
            try {
                Thread.sleep(1000); // Simula trabajo
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            log.info(">>> Correo enviado para PedidoId: {}.", message.getPedidoId());

        } else {
            // Es el mensaje original (status=PENDING)
            log.warn("Estado de pago AÚN PENDIENTE para PedidoId: {}. No se envía correo.",
                    message.getPedidoId());
        }

        // El mensaje se auto-confirma (ACK) al salir del método sin excepción.
    }
}