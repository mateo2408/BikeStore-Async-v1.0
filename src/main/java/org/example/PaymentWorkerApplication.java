package org.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry // Habilitar Spring Retry para los reintentos
public class PaymentWorkerApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentWorkerApplication.class, args);
    }
}