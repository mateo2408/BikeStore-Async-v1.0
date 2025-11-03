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

---

## 🏗️ Arquitectura del Sistema

```
┌──────────────────┐
│   CLIENTE WEB    │  ← Front-end HTML/CSS/JS
│  (Navegador)     │
└────────┬─────────┘
         │ HTTP POST /order
         ▼
┌─────────────────────────┐
│  OrderProducer          │  ← API REST (Puerto 8080)
│  - Recibe pedidos       │
│  - Publica en RabbitMQ  │
└────────┬────────────────┘
         │ RabbitTemplate.send()
         ▼
┌─────────────────────────┐
│      RabbitMQ           │
│   order-exchange        │  ← Fanout Exchange
│   (Enruta a 2 colas)    │
└───┬─────────────────┬───┘
    │                 │
    │                 │
    ▼                 ▼
┌──────────┐      ┌──────────┐
│ payment- │      │  email-  │
│  queue   │      │  queue   │
└────┬─────┘      └────┬─────┘
     │                 │
     │                 │
     ▼                 ▼
┌─────────────┐  ┌─────────────┐
│ Payment     │  │   Email     │
│ Worker      │  │   Worker    │
│ - Retry 3x  │  │ - Notifica  │
│ - 50% fallo │  │             │
└──────┬──────┘  └─────────────┘
       │
       │ (Si falla 3 veces)
       ▼
┌─────────────────┐
│  Dead Letter    │  ← Almacena mensajes fallidos
│     Queue       │
└─────────────────┘
```

### 🔄 Flujo de Procesamiento

1. **Cliente** crea un pedido desde el front-end web o vía API REST
2. **OrderProducerApplication** recibe el pedido y lo publica en `order-exchange`
3. **RabbitMQ** enruta automáticamente el mensaje a:
   - `payment-queue` → Para procesamiento de pago
   - `email-queue` → Para envío de notificación
4. **PaymentWorkerApplication** consume de `payment-queue`:
   - Simula procesamiento de pago (50% probabilidad de fallo)
   - Si falla, **reintenta automáticamente** hasta 3 veces con delay de 2 segundos
   - Si tiene éxito, actualiza el estado a "PAID" y **re-publica** el mensaje
   - Si falla las 3 veces, envía el mensaje a **Dead Letter Queue**
5. **EmailWorkerApplication** consume de `email-queue`:
   - Recibe el mensaje original (status=PENDING)
   - Recibe el mensaje actualizado (status=PAID) si el pago fue exitoso
   - Registra la notificación en logs

---

## 📦 Requisitos Previos

Antes de ejecutar la aplicación, asegúrate de tener instalado:

### 1. Java Development Kit (JDK) 21
```bash
# Verificar instalación
java -version

# Debería mostrar algo como:
# java version "21.0.x"
```

**Instalación:**
- **macOS**: `brew install openjdk@21`
- **Windows**: Descargar de [Oracle](https://www.oracle.com/java/technologies/downloads/#java21) o [Adoptium](https://adoptium.net/)
- **Linux**: `sudo apt install openjdk-21-jdk`

### 2. Apache Maven 3.6+
```bash
# Verificar instalación
mvn -version

# Debería mostrar algo como:
# Apache Maven 3.9.x
```

**Instalación:**
- **macOS**: `brew install maven`
- **Windows**: Descargar de [maven.apache.org](https://maven.apache.org/download.cgi)
- **Linux**: `sudo apt install maven`

### 3. Docker (para RabbitMQ)
```bash
# Verificar instalación
docker --version

# Debería mostrar algo como:
# Docker version 24.x.x
```

**Instalación:**
- **macOS/Windows**: [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- **Linux**: `sudo apt install docker.io`

### 4. Navegador Web Moderno
- Chrome, Firefox, Safari o Edge (última versión)

---

## 🚀 GUÍA PASO A PASO: Ejecutar la Aplicación

### PASO 1: Clonar/Abrir el Proyecto

```bash
# Si ya tienes el proyecto, navega a la carpeta:
cd "/Users/mateocisneros/IdeaProjects/gs-rest-service/BikeStore Async v1.0"

# Verificar que estás en el directorio correcto:
ls
# Deberías ver: pom.xml, src/, README.md, etc.
```

---

### PASO 2: Compilar el Proyecto

```bash
# Compilar y descargar dependencias
mvn clean install

# Esto puede tardar 2-3 minutos la primera vez
# Deberías ver al final:
# [INFO] BUILD SUCCESS
```

**Si hay errores:**
- Verifica que Java 21 esté instalado: `java -version`
- Verifica que Maven esté instalado: `mvn -version`
- Verifica conexión a internet (descarga dependencias)

---

### PASO 3: Iniciar RabbitMQ

RabbitMQ es el **message broker** que maneja las colas de mensajes.

#### Opción A: Con Docker (Recomendado)

```bash
# Iniciar RabbitMQ con Management Plugin
docker run -d --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:3-management

# Verificar que está corriendo:
docker ps | grep rabbitmq

# Deberías ver una línea con "rabbitmq" y "Up X seconds"
```

#### Opción B: RabbitMQ ya instalado localmente

```bash
# Si ya tienes RabbitMQ instalado, solo inícialo:
# macOS:
brew services start rabbitmq

# Linux:
sudo systemctl start rabbitmq-server
```

#### Verificar RabbitMQ

Abre en tu navegador: **http://localhost:15672**
- Usuario: `guest`
- Contraseña: `guest`

Deberías ver el **RabbitMQ Management Dashboard**.

---

### PASO 4: Iniciar las Aplicaciones Spring Boot

La aplicación tiene **3 componentes** que deben ejecutarse **simultáneamente**. Necesitarás abrir **3 terminales** (o usar IntelliJ IDEA).

#### Opción A: Usando Terminales (macOS/Linux/Windows)

**Terminal 1 - Producer API:**
```bash
cd "/Users/mateocisneros/IdeaProjects/gs-rest-service/BikeStore Async v1.0"

mvn spring-boot:run -Dspring-boot.run.main-class=org.example.OrderProducerApplication
```

Espera a ver:
```
Started OrderProducerApplication in X.XXX seconds
```

**NO CIERRES ESTA TERMINAL** ✋

---

**Terminal 2 - Payment Worker:**
```bash
cd "/Users/mateocisneros/IdeaProjects/gs-rest-service/BikeStore Async v1.0"

mvn spring-boot:run -Dspring-boot.run.main-class=org.example.PaymentWorkerApplication
```

Espera a ver:
```
Started PaymentWorkerApplication in X.XXX seconds
```

**NO CIERRES ESTA TERMINAL** ✋

---

**Terminal 3 - Email Worker:**
```bash
cd "/Users/mateocisneros/IdeaProjects/gs-rest-service/BikeStore Async v1.0"

mvn spring-boot:run -Dspring-boot.run.main-class=org.example.EmailWorkerApplication
```

Espera a ver:
```
Started EmailWorkerApplication in X.XXX seconds
```

**NO CIERRES ESTA TERMINAL** ✋

---

#### Opción B: Usando IntelliJ IDEA (Recomendado)

1. **Abrir el proyecto en IntelliJ IDEA**
   - File → Open → Seleccionar la carpeta del proyecto
   - Esperar a que Maven descargue las dependencias

2. **Ejecutar OrderProducerApplication:**
   - Navegar a: `src/main/java/org/example/OrderProducerApplication.java`
   - Clic derecho → **Run 'OrderProducerApplication'**
   - Esperar mensaje: `Started OrderProducerApplication`

3. **Ejecutar PaymentWorkerApplication:**
   - Navegar a: `src/main/java/org/example/PaymentWorkerApplication.java`
   - Clic derecho → **Run 'PaymentWorkerApplication'**
   - Esperar mensaje: `Started PaymentWorkerApplication`

4. **Ejecutar EmailWorkerApplication:**
   - Navegar a: `src/main/java/org/example/EmailWorkerApplication.java`
   - Clic derecho → **Run 'EmailWorkerApplication'**
   - Esperar mensaje: `Started EmailWorkerApplication`

**Nota:** Deberías tener **3 pestañas** en el panel de ejecución de IntelliJ.

---

#### Opción C: Script Automático (macOS)

```bash
# Dar permisos de ejecución:
chmod +x start.sh

# Ejecutar el script:
./start.sh

# El script iniciará las 3 aplicaciones en terminales separadas
```

---

### PASO 5: Verificar que Todo Está Funcionando

#### 5.1 Verificar RabbitMQ

Abre: **http://localhost:15672**

Ve a la pestaña **"Queues"** (arriba), deberías ver:
- ✅ `payment-queue` - Ready: 0, Unacked: 0
- ✅ `email-queue` - Ready: 0, Unacked: 0
- ✅ `dead-letter-queue` - Ready: 0, Unacked: 0

Si no aparecen las colas, **espera 10 segundos** y actualiza la página (las colas se crean automáticamente cuando las aplicaciones se conectan).

#### 5.2 Verificar las Aplicaciones

**Verificar OrderProducerApplication (API):**
```bash
curl http://localhost:8080/

# Debería responder:
# BikeStore API - Sistema de pedidos asíncrono está funcionando
```

**Verificar logs en las terminales/consolas:**
- Todas las aplicaciones deberían mostrar logs sin errores
- No deberías ver mensajes de "Connection refused" o "Cannot connect"

---

### PASO 6: Abrir el Front-end Web

Abre tu navegador en:

```
http://localhost:8080/index.html
```

Deberías ver:
- 🎨 Un **dashboard moderno** con gradiente azul/púrpura
- 📦 Formulario para "Crear Nuevo Pedido"
- 📊 Estadísticas del sistema
- 📝 Log de actividad
- ℹ️ Información del sistema
- ✅ Indicador verde "Conectado al servidor"

---

### PASO 7: Crear tu Primer Pedido

#### Desde el Front-end Web:

1. En el campo **"Detalles del Pedido"**, escribe:
   ```
   Bicicleta Mountain Bike 29" + Casco + Luces LED
   ```

2. Haz clic en **"🚀 Crear Pedido"**

3. Observa:
   - ✅ Mensaje de éxito en el formulario
   - 📝 Nuevas entradas en el Log de Actividad
   - 📊 Estadísticas actualizadas

#### Desde la Terminal (cURL):

```bash
curl -X POST http://localhost:8080/order \
  -H "Content-Type: application/json" \
  -d '{
    "details": "Bicicleta Mountain Bike 29 + Casco + Luces LED"
  }'

# Debería responder:
# Pedido abc123-456... recibido y en procesamiento.
```

---

### PASO 8: Observar el Procesamiento

#### En las Consolas/Terminales:

**Terminal 1 (OrderProducer):**
```
[Thread: http-nio-8080-exec-1] Publicando mensaje. PedidoId: abc123..., Timestamp: 2025-11-03T...
```

**Terminal 2 (PaymentWorker):**
```
[Thread: org.springframework.amqp...] Procesando pago (Intento 1). PedidoId: abc123...
```

Puede que veas:
- ✅ `Pago EXITOSO para PedidoId: abc123...` → El mensaje se procesó
- ⚠️ `Simulación de fallo en pago` → Se reintentará (hasta 3 veces)

**Terminal 3 (EmailWorker):**
```
[Thread: org.springframework.amqp...] Mensaje de email recibido. PedidoId: abc123..., Status: PENDING
```

Si el pago fue exitoso, verás otro mensaje:
```
Mensaje de email recibido. PedidoId: abc123..., Status: PAID
```

#### En RabbitMQ Management:

1. Abre: **http://localhost:15672**
2. Ve a **"Queues"**
3. Observa cómo los números cambian:
   - Mensajes entrando y saliendo de las colas
   - Si hay fallos, verás mensajes en `dead-letter-queue`

---

### PASO 9: Experimentar con el Sistema

#### Crear Múltiples Pedidos:

Crea 5-10 pedidos rápidamente y observa:
- ✅ Procesamiento **paralelo** en múltiples threads
- ✅ Algunos pagos **fallan** (50% probabilidad) y se reintentan
- ✅ Mensajes que fallan 3 veces van a **Dead Letter Queue**
- ✅ Emails se envían para pedidos pendientes y pagados

#### Monitorear Dead Letter Queue:

1. En RabbitMQ Management: **http://localhost:15672**
2. Clic en `dead-letter-queue`
3. Clic en **"Get messages"**
4. Seleccionar **"Ack Mode: Automatic ack"**
5. Clic en **"Get Message(s)"**
6. Verás los pedidos que fallaron permanentemente

#### Ver Logs en Tiempo Real:

En el front-end, el **Log de Actividad** muestra todo lo que sucede:
- 📤 Pedidos enviados
- ✅ Respuestas del servidor
- 📮 Mensajes publicados en RabbitMQ
- ⚡ Enrutamiento a colas

---

## 🎯 URLs Importantes

| Servicio | URL | Credenciales |
|----------|-----|--------------|
| **Front-end Dashboard** | http://localhost:8080/index.html | - |
| **Guía Rápida** | http://localhost:8080/quickstart.html | - |
| **API REST (Health)** | http://localhost:8080/ | - |
| **Crear Pedido (POST)** | http://localhost:8080/order | JSON body |
| **RabbitMQ Management** | http://localhost:15672 | guest / guest |
| **RabbitMQ API** | http://localhost:15672/api/queues | guest / guest |

---

## 🛑 Cómo Detener la Aplicación

### Detener las Aplicaciones Spring Boot:

**Si usas terminales:**
- En cada terminal, presiona: **Ctrl + C**
- Espera a que cada aplicación se detenga

**Si usas IntelliJ:**
- Clic en el botón **Stop** (cuadrado rojo) en cada pestaña de ejecución

### Detener RabbitMQ:

```bash
# Si usas Docker:
docker stop rabbitmq
docker rm rabbitmq

# Si usas RabbitMQ local:
# macOS:
brew services stop rabbitmq

# Linux:
sudo systemctl stop rabbitmq-server
```

---

## 🐛 Solución de Problemas

### ❌ Error: "Port 8080 is already in use"

**Problema:** Otro proceso está usando el puerto 8080.

**Solución:**
```bash
# Encontrar qué proceso usa el puerto:
# macOS/Linux:
lsof -i :8080

# Windows:
netstat -ano | findstr :8080

# Matar el proceso o cambiar el puerto en application.properties:
server.port=8081
```

### ❌ Error: "Cannot connect to RabbitMQ"

**Problema:** RabbitMQ no está corriendo.

**Solución:**
```bash
# Verificar si RabbitMQ está corriendo:
docker ps | grep rabbitmq

# Si no está, iniciarlo:
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management

# Verificar conectividad:
telnet localhost 5672
```

### ❌ Error: "Failed to connect to localhost:8080"

**Problema:** OrderProducerApplication no está corriendo.

**Solución:**
- Verifica que ejecutaste `OrderProducerApplication`
- Revisa los logs en la terminal/consola
- Verifica que no haya errores de compilación

### ❌ Front-end muestra "Desconectado del servidor"

**Problema:** El navegador no puede conectar con el backend.

**Solución:**
1. Verifica que `OrderProducerApplication` esté corriendo
2. Abre http://localhost:8080/ directamente
3. Verifica CORS en `OrderController.java` (debe tener `@CrossOrigin`)
4. Abre la consola del navegador (F12) para ver errores detallados

### ❌ Error: "java.lang.ClassNotFoundException"

**Problema:** Dependencias no descargadas correctamente.

**Solución:**
```bash
# Re-compilar el proyecto:
mvn clean install -U

# Forzar actualización de dependencias:
mvn dependency:purge-local-repository
mvn clean install
```

### ❌ Las colas no aparecen en RabbitMQ

**Problema:** Las aplicaciones no se han conectado todavía.

**Solución:**
- Espera 10-15 segundos después de iniciar las aplicaciones
- Actualiza la página de RabbitMQ Management
- Verifica los logs de las aplicaciones (no debe haber errores de conexión)

### ❌ Todos los mensajes van a Dead Letter Queue

**Problema:** PaymentWorker está fallando constantemente.

**Solución:**
- Es normal que ~50% de los mensajes fallen (es una simulación)
- Si TODOS fallan, revisa los logs de `PaymentWorkerApplication`
- Verifica que `@EnableRetry` esté en `PaymentWorkerApplication`

---

## 📊 Entendiendo los Logs

### Formato de Logs:

```
[Thread: thread-name] Mensaje. PedidoId: uuid, Timestamp: datetime
```

### Ejemplo de Flujo Completo (Exitoso):

```
# OrderProducer:
[Thread: http-nio-8080-exec-1] Publicando mensaje. PedidoId: 123, Timestamp: 2025-11-03T14:23:45

# PaymentWorker:
[Thread: container-1] Procesando pago (Intento 1). PedidoId: 123, Timestamp: 2025-11-03T14:23:45
[Thread: container-1] Pago EXITOSO para PedidoId: 123

# EmailWorker:
[Thread: container-1] Mensaje de email recibido. PedidoId: 123, Status: PENDING
[Thread: container-2] Mensaje de email recibido. PedidoId: 123, Status: PAID
```

### Ejemplo de Flujo con Reintentos:

```
# PaymentWorker:
[Thread: container-1] Procesando pago (Intento 1). PedidoId: 456
[Thread: container-1] Simulación de fallo en pago para PedidoId: 456
[Thread: container-1] Procesando pago (Intento 2). PedidoId: 456
[Thread: container-1] Pago EXITOSO para PedidoId: 456
```

### Ejemplo de Fallo Permanente:

```
# PaymentWorker:
[Thread: container-1] Procesando pago (Intento 1). PedidoId: 789
[Thread: container-1] Simulación de fallo en pago
[Thread: container-1] Procesando pago (Intento 2). PedidoId: 789
[Thread: container-1] Simulación de fallo en pago
[Thread: container-1] Procesando pago (Intento 3). PedidoId: 789
[Thread: container-1] Simulación de fallo en pago
[Thread: container-1] FALLO PERMANENTE. Reintentos agotados. Enviando a DLQ.
```

---

## 📚 Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| **Java** | 21 | Lenguaje de programación |
| **Spring Boot** | 3.2.0 | Framework principal |
| **Spring AMQP** | 3.2.0 | Integración con RabbitMQ |
| **Spring Retry** | - | Sistema de reintentos |
| **RabbitMQ** | 3.x | Message Broker |
| **Jackson** | - | Serialización JSON |
| **Maven** | 3.6+ | Gestión de dependencias |
| **SLF4J/Logback** | - | Logging |
| **HTML5/CSS3/JavaScript** | - | Front-end |

---

## 🎓 Conceptos Demostrados

Este proyecto demuestra los siguientes patrones y conceptos:

### 1. **Mensajería Asíncrona**
- Desacoplamiento de componentes
- Comunicación event-driven
- Procesamiento paralelo

### 2. **Fanout Exchange**
- Un mensaje se enruta a múltiples colas
- Cada consumidor recibe una copia

### 3. **Retry Pattern**
- Reintentos automáticos con `@Retryable`
- Backoff exponencial (delay entre reintentos)
- Método de recuperación con `@Recover`

### 4. **Dead Letter Queue (DLQ)**
- Manejo de mensajes que fallan permanentemente
- Auditoría de fallos
- Prevención de pérdida de datos

### 5. **Multi-threading**
- Procesamiento concurrente
- Thread pools de Spring AMQP
- Logs con información de threads

### 6. **Idempotencia**
- Mensajes pueden procesarse múltiples veces
- Importante en sistemas distribuidos

---

## 📁 Estructura del Proyecto

```
BikeStore Async v1.0/
│
├── src/main/
│   ├── java/org/example/
│   │   │
│   │   ├── OrderProducerApplication.java    # 🚀 Main - API REST
│   │   ├── PaymentWorkerApplication.java    # 💳 Main - Payment Worker
│   │   ├── EmailWorkerApplication.java      # 📧 Main - Email Worker
│   │   │
│   │   ├── OrderController.java             # 🎮 REST Controller
│   │   ├── PaymentListener.java             # 💰 Listener con @Retryable
│   │   ├── EmailListener.java               # 📬 Listener de emails
│   │   │
│   │   ├── RabbitMQConfig.java              # ⚙️ Configuración de colas
│   │   └── OrderMessage.java                # 📦 POJO del mensaje
│   │
│   └── resources/
│       ├── application.properties           # 🔧 Configuración Spring
│       └── static/                          # 🌐 Front-end web
│           ├── index.html                   # Dashboard principal
│           ├── styles.css                   # Estilos CSS
│           ├── app.js                       # Lógica JavaScript
│           └── quickstart.html              # Guía rápida
│
├── pom.xml                                  # 📋 Dependencias Maven
├── README.md                                # 📖 Este archivo
├── FRONTEND.md                              # 🎨 Guía del front-end
└── start.sh                                 # 🔧 Script de inicio (macOS)
```

---

## 🎯 Casos de Uso y Testing

### Caso 1: Pedido Exitoso

1. Crear pedido desde el front-end
2. Payment Worker procesa el pago exitosamente (1er intento)
3. Email Worker recibe notificación con status=PENDING
4. Payment Worker re-publica mensaje con status=PAID
5. Email Worker recibe notificación con status=PAID

**Resultado:** 2 notificaciones de email (PENDING + PAID)

### Caso 2: Pedido con Reintentos

1. Crear pedido
2. Payment Worker falla en intento 1
3. Espera 2 segundos → Reintenta (intento 2)
4. Payment Worker procesa exitosamente
5. Email Worker recibe notificaciones

**Resultado:** Pedido procesado después de 2 intentos

### Caso 3: Pedido Fallido Permanentemente

1. Crear pedido
2. Payment Worker falla en intento 1, 2 y 3
3. Después de 3 fallos, se ejecuta `@Recover`
4. Mensaje enviado a Dead Letter Queue
5. Email Worker solo recibe notificación con status=PENDING

**Resultado:** Mensaje en DLQ, pago no procesado

### Caso 4: Alta Carga

1. Crear 20 pedidos rápidamente (usar bucle con cURL)
2. Observar procesamiento paralelo en múltiples threads
3. Ver cómo RabbitMQ balancea la carga
4. Algunos pedidos se procesan mientras otros esperan en cola

**Resultado:** Sistema maneja carga sin bloqueos

---

## 🚀 Siguientes Pasos Sugeridos

Una vez que tengas el sistema funcionando, puedes:

### 1. Modificar la Probabilidad de Fallo
En `PaymentListener.java`, línea ~48:
```java
// Cambiar de 0.5 a otro valor:
if (Math.random() < 0.2) {  // 20% de fallo
```

### 2. Ajustar los Reintentos
En `PaymentListener.java`, línea ~32:
```java
@Retryable(
    maxAttempts = 5,        // Cambiar a 5 intentos
    backoff = @Backoff(delay = 5000)  // 5 segundos de delay
)
```

### 3. Agregar Más Campos al Pedido
En `OrderMessage.java`, agregar:
```java
private Double precio;
private String clienteEmail;
```

### 4. Implementar Estadísticas Reales
Conectar el front-end con RabbitMQ Management API para obtener estadísticas reales de las colas.

### 5. Agregar Persistencia
Guardar pedidos en una base de datos (H2, PostgreSQL, MongoDB).

### 6. Implementar Autenticación
Agregar Spring Security para proteger las APIs.

---

## 📞 Soporte y Recursos

### Documentación Oficial:
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Spring AMQP](https://spring.io/projects/spring-amqp)
- [RabbitMQ](https://www.rabbitmq.com/documentation.html)
- [Spring Retry](https://github.com/spring-projects/spring-retry)

### Archivos del Proyecto:
- `FRONTEND.md` - Guía detallada del front-end
- `src/main/resources/static/quickstart.html` - Verificación rápida del sistema

---

## 📝 Notas Importantes

⚠️ **Este es un proyecto de demostración:**
- El procesamiento de pagos es **simulado** (50% fallo aleatorio)
- El envío de emails solo **registra en logs**
- No hay persistencia en base de datos
- No hay autenticación/autorización

✅ **Ideal para aprender:**
- Mensajería asíncrona con RabbitMQ
- Patrones de reintentos
- Dead Letter Queues
- Arquitecturas event-driven
- Spring Boot + Spring AMQP

---

## 🎉 ¡Listo!

Si seguiste todos los pasos, ahora deberías tener:

✅ RabbitMQ corriendo con 3 colas configuradas  
✅ 3 aplicaciones Spring Boot ejecutándose  
✅ Front-end web accesible y funcional  
✅ Capacidad de crear pedidos y ver el flujo completo  
✅ Logs detallados de todo el procesamiento  

**¡Disfruta explorando la mensajería asíncrona con BikeStore! 🚴‍♂️**

---

**Fecha de actualización:** Noviembre 2025  
**Versión:** 1.0  
**Autor:** Sistema BikeStore Async

