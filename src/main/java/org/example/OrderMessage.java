package org.example;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

// Implementamos Serializable para que Spring AMQP pueda serializarlo
public class OrderMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private UUID pedidoId;
    private String orderDetails;
    private String paymentStatus; // Ej: "PENDING", "PAID"
    private Instant timestamp;

    // Constructor por defecto para deserialización JSON
    public OrderMessage() {
    }

    // Constructor para nuevos pedidos
    public OrderMessage(UUID pedidoId, String orderDetails, Instant timestamp) {
        this.pedidoId = pedidoId;
        this.orderDetails = orderDetails;
        this.timestamp = timestamp;
        this.paymentStatus = "PENDING"; // Estado inicial
    }

    // Getters y Setters
    public UUID getPedidoId() { return pedidoId; }
    public void setPedidoId(UUID pedidoId) { this.pedidoId = pedidoId; }
    public String getOrderDetails() { return orderDetails; }
    public void setOrderDetails(String orderDetails) { this.orderDetails = orderDetails; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "OrderMessage{" +
                "pedidoId=" + pedidoId +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}