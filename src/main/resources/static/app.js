// Configuración de la API
const API_CONFIG = {
    baseUrl: 'http://localhost:8080',
    endpoints: {
        createOrder: '/order',
        // Endpoints para estadísticas (opcional - implementar en el backend si se desea)
        stats: '/api/stats'
    }
};

// Estado de la aplicación
const appState = {
    totalOrders: 0,
    autoScroll: true,
    isConnected: false
};

// Elementos DOM
const elements = {
    orderForm: document.getElementById('orderForm'),
    orderDetails: document.getElementById('orderDetails'),
    orderResponse: document.getElementById('orderResponse'),
    activityLog: document.getElementById('activityLog'),
    clearLog: document.getElementById('clearLog'),
    autoScroll: document.getElementById('autoScroll'),
    refreshStats: document.getElementById('refreshStats'),
    connectionStatus: document.getElementById('connectionStatus'),
    connectionText: document.getElementById('connectionText'),
    totalOrders: document.getElementById('totalOrders'),
    paymentQueueCount: document.getElementById('paymentQueueCount'),
    emailQueueCount: document.getElementById('emailQueueCount'),
    dlqCount: document.getElementById('dlqCount')
};

// Inicialización
document.addEventListener('DOMContentLoaded', () => {
    initEventListeners();
    checkServerConnection();
    addLog('Sistema iniciado', 'info');
    addLog('Esperando pedidos...', 'info');
});

// Event Listeners
function initEventListeners() {
    elements.orderForm.addEventListener('submit', handleOrderSubmit);
    elements.clearLog.addEventListener('click', clearActivityLog);
    elements.autoScroll.addEventListener('change', toggleAutoScroll);
    elements.refreshStats.addEventListener('click', refreshStatistics);
}

// Manejar envío de pedido
async function handleOrderSubmit(e) {
    e.preventDefault();

    const orderDetails = elements.orderDetails.value.trim();

    if (!orderDetails) {
        showResponse('Por favor ingresa los detalles del pedido', 'error');
        return;
    }

    // Mostrar loading
    const submitButton = elements.orderForm.querySelector('button[type="submit"]');
    const originalButtonText = submitButton.innerHTML;
    submitButton.innerHTML = '<div class="loading"></div> Procesando...';
    submitButton.disabled = true;

    try {
        addLog(`📤 Enviando pedido: ${orderDetails}`, 'info');

        const response = await fetch(`${API_CONFIG.baseUrl}${API_CONFIG.endpoints.createOrder}`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                details: orderDetails
            })
        });

        if (!response.ok) {
            throw new Error(`Error HTTP: ${response.status}`);
        }

        const data = await response.text();

        // Actualizar estado
        appState.totalOrders++;
        elements.totalOrders.textContent = appState.totalOrders;

        // Mostrar respuesta exitosa
        showResponse(`✅ ${data}`, 'success');
        addLog(`✅ Pedido creado exitosamente: ${data}`, 'success');
        addLog(`📮 Mensaje publicado en order-exchange`, 'info');
        addLog(`⚡ RabbitMQ enrutando a payment-queue y email-queue`, 'info');

        // Limpiar formulario
        elements.orderDetails.value = '';

        // Simular actualización de estadísticas
        updateMockStats();

    } catch (error) {
        console.error('Error al crear pedido:', error);
        showResponse(`❌ Error al crear pedido: ${error.message}`, 'error');
        addLog(`❌ Error: ${error.message}`, 'error');
        updateConnectionStatus(false);
    } finally {
        // Restaurar botón
        submitButton.innerHTML = originalButtonText;
        submitButton.disabled = false;
    }
}

// Mostrar respuesta
function showResponse(message, type) {
    elements.orderResponse.textContent = message;
    elements.orderResponse.className = `response ${type} show`;

    setTimeout(() => {
        elements.orderResponse.classList.remove('show');
    }, 5000);
}

// Agregar entrada al log
function addLog(message, type = 'info') {
    const timestamp = new Date().toLocaleTimeString('es-ES');
    const logEntry = document.createElement('div');
    logEntry.className = `log-entry ${type}`;

    const icon = {
        info: 'ℹ️',
        success: '✅',
        error: '❌',
        warning: '⚠️'
    }[type] || 'ℹ️';

    logEntry.innerHTML = `
        <span class="log-time">[${timestamp}]</span>
        <span>${icon} ${message}</span>
    `;

    elements.activityLog.appendChild(logEntry);

    if (appState.autoScroll) {
        elements.activityLog.scrollTop = elements.activityLog.scrollHeight;
    }
}

// Limpiar log
function clearActivityLog() {
    elements.activityLog.innerHTML = '';
    addLog('Log limpiado', 'info');
}

// Toggle auto-scroll
function toggleAutoScroll(e) {
    appState.autoScroll = e.target.checked;
    addLog(`Auto-scroll ${appState.autoScroll ? 'activado' : 'desactivado'}`, 'info');
}

// Verificar conexión con el servidor
async function checkServerConnection() {
    try {
        const response = await fetch(`${API_CONFIG.baseUrl}/actuator/health`, {
            method: 'GET',
            headers: {
                'Accept': 'application/json'
            }
        });

        updateConnectionStatus(response.ok);

        if (response.ok) {
            addLog('✅ Conexión establecida con el servidor', 'success');
        }
    } catch (error) {
        // Intentar sin actuator
        try {
            const response = await fetch(`${API_CONFIG.baseUrl}`, {
                method: 'GET',
                mode: 'no-cors'
            });
            updateConnectionStatus(true);
            addLog('✅ Servidor detectado (esperando en puerto 8080)', 'success');
        } catch (err) {
            updateConnectionStatus(false);
            addLog('⚠️ No se pudo conectar al servidor. Asegúrate de que OrderProducerApplication esté ejecutándose en puerto 8080', 'warning');
        }
    }
}

// Actualizar estado de conexión
function updateConnectionStatus(isConnected) {
    appState.isConnected = isConnected;
    elements.connectionStatus.className = `status-indicator ${isConnected ? 'connected' : 'disconnected'}`;
    elements.connectionText.textContent = isConnected ? 'Conectado al servidor' : 'Desconectado del servidor';
}

// Actualizar estadísticas (mock)
function updateMockStats() {
    // Simular estadísticas de colas
    // En un entorno real, esto vendría de RabbitMQ Management API

    const paymentQueueMock = Math.floor(Math.random() * 5);
    const emailQueueMock = Math.floor(Math.random() * 3);
    const dlqMock = Math.floor(Math.random() * 2);

    elements.paymentQueueCount.textContent = paymentQueueMock;
    elements.emailQueueCount.textContent = emailQueueMock;
    elements.dlqCount.textContent = dlqMock;

    // Agregar animación
    [elements.paymentQueueCount, elements.emailQueueCount, elements.dlqCount].forEach(el => {
        el.style.transform = 'scale(1.2)';
        setTimeout(() => {
            el.style.transform = 'scale(1)';
        }, 200);
    });
}

// Refrescar estadísticas
async function refreshStatistics() {
    const button = elements.refreshStats;
    const originalText = button.innerHTML;

    button.innerHTML = '<div class="loading"></div> Actualizando...';
    button.disabled = true;

    addLog('🔄 Actualizando estadísticas...', 'info');

    try {
        // Intentar obtener estadísticas de RabbitMQ Management API
        // Requiere RabbitMQ Management Plugin habilitado
        const rabbitMQUrl = 'http://localhost:15672/api/queues/%2F';

        try {
            const response = await fetch(rabbitMQUrl, {
                headers: {
                    'Authorization': 'Basic ' + btoa('guest:guest')
                }
            });

            if (response.ok) {
                const queues = await response.json();

                const paymentQueue = queues.find(q => q.name === 'payment-queue');
                const emailQueue = queues.find(q => q.name === 'email-queue');
                const dlq = queues.find(q => q.name === 'dead-letter-queue');

                elements.paymentQueueCount.textContent = paymentQueue?.messages || 0;
                elements.emailQueueCount.textContent = emailQueue?.messages || 0;
                elements.dlqCount.textContent = dlq?.messages || 0;

                addLog('✅ Estadísticas actualizadas desde RabbitMQ', 'success');
            } else {
                throw new Error('RabbitMQ Management API no disponible');
            }
        } catch (error) {
            // Fallback a estadísticas mock
            updateMockStats();
            addLog('⚠️ Usando estadísticas simuladas (RabbitMQ Management API no disponible)', 'warning');
        }

    } finally {
        button.innerHTML = originalText;
        button.disabled = false;
    }
}

// Auto-refresh de estadísticas cada 5 segundos
setInterval(() => {
    if (appState.isConnected) {
        updateMockStats();
    }
}, 5000);

// Notificaciones del navegador (opcional)
function requestNotificationPermission() {
    if ('Notification' in window && Notification.permission === 'default') {
        Notification.requestPermission();
    }
}

function showNotification(title, body) {
    if ('Notification' in window && Notification.permission === 'granted') {
        new Notification(title, {
            body: body,
            icon: '/favicon.ico',
            badge: '/favicon.ico'
        });
    }
}

// Exportar funciones para uso en consola (debugging)
window.bikeStoreApp = {
    addLog,
    checkConnection: checkServerConnection,
    clearLog: clearActivityLog,
    getState: () => appState,
    refreshStats: refreshStatistics
};

// Log de bienvenida en consola
console.log('%c🚴 BikeStore Async System', 'font-size: 20px; font-weight: bold; color: #2563eb;');
console.log('%cFront-end cargado correctamente', 'color: #10b981;');
console.log('%cAPI URL:', 'font-weight: bold;', API_CONFIG.baseUrl);
console.log('%cUtiliza window.bikeStoreApp para debugging', 'color: #6b7280;');

