# 🚴 BikeStore - Sistema de Pedidos Asíncrono

## 📋 Descripción General

BikeStore es un sistema distribuido de procesamiento de pedidos que demuestra el uso de **mensajería asíncrona con RabbitMQ**. El sistema procesa pedidos de bicicletas de forma paralela utilizando workers independientes para pagos y notificaciones por email.

### ✨ Características Principales

- ✅ **API REST** para recibir pedidos
- ✅ **Procesamiento asíncrono** con RabbitMQ
- ✅ **Workers independientes** para pagos y emails
- ✅ **Sistema de reintentos automáticos** (hasta 3 intentos)
- ✅ **Dead Letter Queue** para mensajes fallidos
- ✅ **Front-end web moderno** e interactivo
- ✅ **Logs detallados** con información de threads y timestamps

---

## 🏗️ Arquitectura del Sistema

```
┌─────────────┐
│   Cliente   │
│  (Frontend) │
└──────┬──────┘
       │ HTTP POST
       ▼
┌─────────────────────┐
│ OrderProducer       │
│ (API REST)          │
│ Puerto: 8080        │
└──────┬──────────────┘
       │ Publish
       ▼
┌─────────────────────┐
│   RabbitMQ          │
│   order-exchange    │
│   (Fanout)          │
└──┬───────────────┬──┘
   │               │
   ▼               ▼
┌──────────┐  ┌──────────┐
│ payment- │  │  email-  │
│  queue   │  │  queue   │
└────┬─────┘  └────┬─────┘
     │             │
     ▼             ▼
┌─────────┐  ┌─────────┐
│ Payment │  │  Email  │
│ Worker  │  │ Worker  │
└─────────┘  └─────────┘
     │
     ▼ (si falla 3 veces)
┌─────────────────┐
│ Dead Letter     │
│ Queue (DLQ)     │
└─────────────────┘
```

## 🚀 Requisitos Previos

- **Java 21** o superior
- **Maven 3.6+**
- **RabbitMQ** en ejecución (Docker recomendado)
- **Navegador web** moderno

### Iniciar RabbitMQ con Docker

```bash
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3-management
```

Acceder a RabbitMQ Management: http://localhost:15672
- Usuario: `guest`
- Password: `guest`

## 📦 Instalación

1. **Clonar el repositorio** (o navegar a la carpeta del proyecto)

2. **Compilar el proyecto**:
```bash
mvn clean install
```

## ▶️ Ejecución

El sistema tiene **3 aplicaciones Spring Boot** que deben ejecutarse simultáneamente:

### 1. Producer API (Obligatorio)
```bash
mvn spring-boot:run -Dspring-boot.run.main-class=org.example.OrderProducerApplication
```
- Puerto: `8080`
- Función: API REST que recibe pedidos y publica en RabbitMQ

### 2. Payment Worker (Obligatorio)
```bash
mvn spring-boot:run -Dspring-boot.run.main-class=org.example.PaymentWorkerApplication
```
- Función: Procesa pagos con reintentos automáticos (máximo 3 intentos)

### 3. Email Worker (Obligatorio)
```bash
mvn spring-boot:run -Dspring-boot.run.main-class=org.example.EmailWorkerApplication
```
- Función: Envía notificaciones por email

### Desde IntelliJ IDEA

1. Abrir el proyecto
2. Ejecutar `OrderProducerApplication` (Run ▶️)
3. Ejecutar `PaymentWorkerApplication` (Run ▶️)
4. Ejecutar `EmailWorkerApplication` (Run ▶️)

## 🌐 Usar el Front-end

1. **Asegúrate de que OrderProducerApplication esté ejecutándose** en puerto 8080

2. **Abrir el front-end** en tu navegador:
   ```
   http://localhost:8080/index.html
   ```

3. **Interactuar con la aplicación**:
   - Ingresar detalles del pedido en el formulario
   - Hacer clic en "Crear Pedido"
   - Observar los logs en tiempo real
   - Ver las estadísticas de las colas

## 🧪 Pruebas con cURL

### Crear un pedido
```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "details": "Bicicleta Mountain Bike 29 + Casco + Luces LED"
  }'
```

### Verificar salud del sistema
```bash
curl http://localhost:8080/
```

## 📊 Monitoreo

### Ver las colas en RabbitMQ Management
1. Abrir http://localhost:15672
2. Login: `guest` / `guest`
3. Ir a "Queues" para ver:
   - `payment-queue`: Mensajes pendientes de pago
   - `email-queue`: Emails pendientes
   - `dead-letter-queue`: Mensajes que fallaron permanentemente

### Logs de la aplicación
Los logs en consola muestran:
- **Thread ID**: Qué hilo procesa el mensaje
- **Pedido ID**: UUID del pedido
- **Timestamp**: Marca temporal
- **Intentos**: Número de reintentos (Payment Worker)

## 🔧 Configuración

Archivo: `src/main/resources/application.properties`

```properties
# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# JSON deserialización
spring.amqp.support.json.trusted.packages=org.example

# Retry configuration
spring.rabbitmq.listener.simple.retry.enabled=false
spring.rabbitmq.listener.simple.default-requeue-rejected=false
```

## 🎯 Flujo de Trabajo

1. **Cliente** crea un pedido a través del front-end o API REST
2. **OrderProducerApplication** recibe el pedido y lo publica en `order-exchange`
3. **RabbitMQ** enruta el mensaje a `payment-queue` y `email-queue` (Fanout)
4. **PaymentWorkerApplication** consume de `payment-queue`:
   - Simula procesamiento de pago (50% probabilidad de fallo)
   - Si falla, reintenta hasta 3 veces (con delay de 2s)
   - Si tiene éxito, actualiza el estado y re-publica el mensaje
   - Si falla 3 veces, envía a Dead Letter Queue
5. **EmailWorkerApplication** consume de `email-queue` y registra el evento

## 📁 Estructura del Proyecto

```
BikeStore Async v1.0/
├── src/main/
│   ├── java/org/example/
│   │   ├── OrderProducerApplication.java   # Main - Producer API
│   │   ├── PaymentWorkerApplication.java   # Main - Payment Worker
│   │   ├── EmailWorkerApplication.java     # Main - Email Worker
│   │   ├── OrderController.java            # REST API Controller
│   │   ├── PaymentListener.java            # Listener con @Retryable
│   │   ├── EmailListener.java              # Listener de emails
│   │   ├── RabbitMQConfig.java             # Configuración de colas
│   │   └── OrderMessage.java               # POJO del mensaje
│   └── resources/
│       ├── application.properties          # Configuración Spring
│       └── static/                         # Front-end web
│           ├── index.html                  # Interfaz principal
│           ├── styles.css                  # Estilos
│           └── app.js                      # Lógica JavaScript
└── pom.xml                                 # Dependencias Maven
```

## 🎨 Características del Front-end

- ✅ **Interfaz moderna y responsiva**
- ✅ **Formulario para crear pedidos**
- ✅ **Log de actividad en tiempo real**
- ✅ **Estadísticas de colas** (simuladas)
- ✅ **Indicador de conexión** con el servidor
- ✅ **Diseño adaptable** (mobile-friendly)
- ✅ **Animaciones suaves**

## 🐛 Troubleshooting

### Error: Cannot connect to RabbitMQ
- Verificar que RabbitMQ esté corriendo: `docker ps`
- Verificar puerto 5672: `telnet localhost 5672`

### Error: Port 8080 already in use
- Cambiar puerto en `application.properties`:
  ```properties
  server.port=8081
  ```
- Actualizar `API_CONFIG.baseUrl` en `app.js`

### Front-end no se conecta
- Verificar que OrderProducerApplication esté corriendo
- Abrir consola del navegador (F12) para ver errores
- Verificar CORS habilitado en OrderController

### Mensajes en Dead Letter Queue
- Es normal (simula fallos del 50%)
- Revisar logs de PaymentWorkerApplication
- Ver DLQ en RabbitMQ Management

## 📚 Tecnologías Utilizadas

- **Spring Boot 3.2.0** - Framework principal
- **Spring AMQP** - Integración con RabbitMQ
- **Spring Retry** - Sistema de reintentos
- **RabbitMQ** - Message Broker
- **Jackson** - Serialización JSON
- **SLF4J/Logback** - Logging
- **HTML5/CSS3/JavaScript** - Front-end

## 📝 Notas Importantes

- El **PaymentWorker** tiene un 50% de probabilidad de fallo para demostrar el sistema de reintentos
- Los mensajes se procesan de forma **asíncrona** e **independiente**
- El sistema soporta **múltiples instancias** de workers para escalabilidad
- El **Dead Letter Queue** permite auditoría de mensajes fallidos

## 🤝 Contribuir

Para contribuir al proyecto:
1. Fork el repositorio
2. Crear una rama: `git checkout -b feature/nueva-funcionalidad`
3. Commit: `git commit -m 'Agregar nueva funcionalidad'`
4. Push: `git push origin feature/nueva-funcionalidad`
5. Crear Pull Request

## 📄 Licencia

Este proyecto es un ejemplo educativo para demostrar patrones de mensajería asíncrona con Spring Boot y RabbitMQ.

---

**¡Disfruta explorando la mensajería asíncrona con BikeStore! 🚴‍♂️**

