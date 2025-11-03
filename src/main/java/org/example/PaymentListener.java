package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class PaymentListener {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private static final Logger log = LoggerFactory.getLogger(PaymentListener.class);

    /**
     * Consume de la 'payment-queue'.
     * @Retryable intentará ejecutar esto 3 veces (1 intento + 2 reintentos).
     */
    @RabbitListener(queues = RabbitMQConfig.PAYMENT_QUEUE)
    @Retryable(
            value = { RuntimeException.class }, // Reintentar solo en esta excepción
            maxAttempts = 3, // 1 intento + 2 reintentos = 3 intentos máx.
            backoff = @Backoff(delay = 2000) // Espera 2s entre reintentos
    )
    public void handlePayment(OrderMessage message,
                              @Header(name = "x-death", required = false) Map<String, ?> xDeath) {

        long retryCount = (xDeath != null) ? (long) xDeath.get("count") : 0;

        // Logging requerido [cite: 62]
        log.info("[Thread: {}] Procesando pago (Intento {}). PedidoId: {}, Timestamp: {}",
                Thread.currentThread().getName(),
                retryCount + 1,
                message.getPedidoId(),
                message.getTimestamp());

        // Simulación de fallo del 50% [cite: 51, 58]
        if (Math.random() < 0.5) {
            log.warn("Simulación de fallo en pago para PedidoId: {}", message.getPedidoId());
            // Lanzamos una excepción para que Spring Retry la capture
            throw new RuntimeException("Fallo simulado en el procesamiento de pago");
        }

        // --- Procesamiento Exitoso ---
        log.info("Pago EXITOSO para PedidoId: {}", message.getPedidoId());

        // Actualiza el estado a PAGADO [cite: 57]
        message.setPaymentStatus("PAID");
        message.setTimestamp(java.time.Instant.now());

        // Re-publica el mensaje actualizado en el exchange original [cite: 57]
        // Esto permite que el EmailWorker reciba la versión con "paymentStatus=PAID"
        rabbitTemplate.convertAndSend(RabbitMQConfig.ORDER_EXCHANGE, "", message);
    }

    /**
     * Método 'Recover'.
     * Se ejecuta cuando @Retryable agota sus 3 intentos.
     * Mueve el mensaje a la DLQ manualmente.
     */
    @Recover
    public void recover(RuntimeException e, OrderMessage message) {
        log.error("[Thread: {}] FALLO PERMANENTE. Reintentos agotados para PedidoId: {}. Enviando a DLQ.",
                Thread.currentThread().getName(),
                message.getPedidoId());

        // En lugar de dejar que la configuración de la cola (DLX) lo mueva,
        // lo cual es una opción, lo enviamos manualmente al DLX
        // para un control explícito.
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.DEAD_LETTER_EXCHANGE,
                RabbitMQConfig.DEAD_LETTER_QUEUE, // El DLX es Direct, usamos el nombre de la cola como routing key
                message
        );

        // NOTA: Para que el mensaje original sea eliminado de 'payment-queue',
        // debemos asegurarnos de que no se lance una excepción aquí.
        // Si usamos 'AmqpRejectAndDontRequeueException' en el listener
        // en lugar de Retryable, el DLX de la cola se activaría automáticamente.
        // Con Spring Retry, este método @Recover es más limpio.
    }


    /**
     * (Opcional pero recomendado)
     * Un listener para la propia Dead-Letter Queue, para análisis.
     */
    @RabbitListener(queues = RabbitMQConfig.DEAD_LETTER_QUEUE)
    public void handleDeadLetter(OrderMessage message) {
        log.error("=== MENSAJE EN DEAD-LETTER QUEUE (DLQ) ===");
        log.error("Recibido mensaje fallido para análisis. PedidoId: {}", message.getPedidoId());
        log.error("Mensaje: {}", message);
        log.error("==========================================");
        // Aquí se podría guardar en BD, notificar a administradores, etc.
    }
}