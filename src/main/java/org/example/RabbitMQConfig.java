package org.example;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Nombres de los componentes
    public static final String ORDER_EXCHANGE = "order-exchange";
    public static final String PAYMENT_QUEUE = "payment-queue";
    public static final String EMAIL_QUEUE = "email-queue";

    // Componentes para Dead-Lettering
    public static final String DEAD_LETTER_EXCHANGE = "order-dlx";
    public static final String DEAD_LETTER_QUEUE = "dead-letter-queue";

    /**
     * Define el Exchange principal.
     * Será un Fanout Exchange para enrutar copias a ambas colas[cite: 55].
     */
    @Bean
    FanoutExchange orderExchange() {
        return new FanoutExchange(ORDER_EXCHANGE);
    }

    /**
     * Define el Dead-Letter Exchange (DLX).
     * Cuando un mensaje en 'payment-queue' falla permanentemente,
     * se enruta a este exchange.
     */
    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE);
    }

    /**
     * Define la cola de pagos (PaymentWorker).
     * Se configura para enviar mensajes fallidos (muertos) al DEAD_LETTER_EXCHANGE.
     */
    @Bean
    Queue paymentQueue() {
        return QueueBuilder.durable(PAYMENT_QUEUE)
                .withArgument("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE)
                .build();
    }

    /**
     * Define la cola de correos (EmailWorker).
     */
    @Bean
    Queue emailQueue() {
        return new Queue(EMAIL_QUEUE);
    }

    /**
     * Define la Dead-Letter Queue (DLQ).
     */
    @Bean
    Queue deadLetterQueue() {
        return new Queue(DEAD_LETTER_QUEUE);
    }

    // --- Bindings (Enlaces) ---

    /**
     * Enlaza la cola de pagos al exchange principal[cite: 55].
     */
    @Bean
    Binding paymentBinding(Queue paymentQueue, FanoutExchange orderExchange) {
        return BindingBuilder.bind(paymentQueue).to(orderExchange);
    }

    /**
     * Enlaza la cola de emails al exchange principal[cite: 55].
     */
    @Bean
    Binding emailBinding(Queue emailQueue, FanoutExchange orderExchange) {
        return BindingBuilder.bind(emailQueue).to(orderExchange);
    }

    /**
     * Enlaza la DLQ al DLX.
     */
    @Bean
    Binding dlqBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).withQueueName();
    }

    /**
     * Configura el convertidor de mensajes para usar JSON,
     * permitiendo enviar y recibir POJOs (OrderMessage).
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
