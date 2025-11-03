#!/bin/bash

echo "🚴 BikeStore - Sistema de Pedidos Asíncrono"
echo "=========================================="
echo ""

# Verificar si RabbitMQ está corriendo
echo "📋 Verificando RabbitMQ..."
if ! docker ps | grep -q rabbitmq; then
    echo "⚠️  RabbitMQ no está corriendo. Iniciando..."
    docker run -d --name rabbitmq \
      -p 5672:5672 \
      -p 15672:15672 \
      rabbitmq:3-management
    echo "✅ RabbitMQ iniciado"
    sleep 5
else
    echo "✅ RabbitMQ está corriendo"
fi

echo ""
echo "🚀 Iniciando aplicaciones Spring Boot..."
echo ""

# Directorio base
BASE_DIR=$(pwd)

# Compilar proyecto
echo "📦 Compilando proyecto..."
mvn clean package -DskipTests

# Iniciar OrderProducerApplication en una nueva terminal
echo "▶️  Iniciando OrderProducerApplication (puerto 8080)..."
osascript -e 'tell app "Terminal" to do script "cd '"$BASE_DIR"' && mvn spring-boot:run -Dspring-boot.run.main-class=org.example.OrderProducerApplication"'

sleep 3

# Iniciar PaymentWorkerApplication en una nueva terminal
echo "▶️  Iniciando PaymentWorkerApplication..."
osascript -e 'tell app "Terminal" to do script "cd '"$BASE_DIR"' && mvn spring-boot:run -Dspring-boot.run.main-class=org.example.PaymentWorkerApplication"'

sleep 3

# Iniciar EmailWorkerApplication en una nueva terminal
echo "▶️  Iniciando EmailWorkerApplication..."
osascript -e 'tell app "Terminal" to do script "cd '"$BASE_DIR"' && mvn spring-boot:run -Dspring-boot.run.main-class=org.example.EmailWorkerApplication"'

sleep 3

echo ""
echo "✅ Todas las aplicaciones están iniciando..."
echo ""
echo "📊 URLs importantes:"
echo "   - Front-end:          http://localhost:8080/index.html"
echo "   - API REST:           http://localhost:8080/order"
echo "   - RabbitMQ Management: http://localhost:15672 (guest/guest)"
echo ""
echo "🌐 Abre tu navegador en: http://localhost:8080/index.html"
echo ""

