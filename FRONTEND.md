# 🚴 BikeStore - Front-end Unificado

## Vista Previa del Dashboard

```
╔═══════════════════════════════════════════════════════════════════════════╗
║                                                                           ║
║          🚴 BikeStore - Sistema de Gestión de Pedidos Asíncrono          ║
║     Gestión de pedidos con RabbitMQ, pagos y notificaciones por email    ║
║                                                                           ║
╚═══════════════════════════════════════════════════════════════════════════╝

┌─────────────────────────────────────────────────────────────────────────┐
│ 📦 Crear Nuevo Pedido                                                   │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  Detalles del Pedido:                                                   │
│  ┌────────────────────────────────────────────────────────────────┐    │
│  │ Bicicleta Mountain Bike 29" + Casco + Luces LED               │    │
│  │                                                                │    │
│  └────────────────────────────────────────────────────────────────┘    │
│                                                                         │
│           [ 🚀 Crear Pedido ]                                           │
│                                                                         │
│  ✅ Pedido abc123 recibido y en procesamiento.                          │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 📊 Estado del Sistema                                                   │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │ 📮           │  │ 📧           │  │ ☠️           │  │ ✅         │ │
│  │ Cola Pagos   │  │ Cola Emails  │  │ Dead Letter  │  │ Pedidos    │ │
│  │     2        │  │     1        │  │     0        │  │    5       │ │
│  │ pendientes   │  │ pendientes   │  │ fallidos     │  │ creados    │ │
│  └──────────────┘  └──────────────┘  └──────────────┘  └────────────┘ │
│                                                                         │
│           [ 🔄 Actualizar Estadísticas ]                                │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ 📝 Log de Actividad              [ 🗑️ Limpiar ] ☑ Auto-scroll         │
├─────────────────────────────────────────────────────────────────────────┤
│ ╔═══════════════════════════════════════════════════════════════════╗ │
│ ║ [14:23:45] ℹ️  Sistema iniciado                                   ║ │
│ ║ [14:23:45] ℹ️  Esperando pedidos...                               ║ │
│ ║ [14:24:12] ✅ Conexión establecida con el servidor                ║ │
│ ║ [14:25:03] 📤 Enviando pedido: Bicicleta Mountain Bike 29        ║ │
│ ║ [14:25:03] ✅ Pedido creado exitosamente: Pedido abc123...       ║ │
│ ║ [14:25:03] 📮 Mensaje publicado en order-exchange                ║ │
│ ║ [14:25:03] ⚡ RabbitMQ enrutando a payment-queue y email-queue   ║ │
│ ║ [14:25:10] 🔄 Actualizando estadísticas...                       ║ │
│ ║ [14:25:10] ✅ Estadísticas actualizadas                          ║ │
│ ╚═══════════════════════════════════════════════════════════════════╝ │
└─────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ ℹ️  Información del Sistema                                             │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  🔧 Arquitectura:                                                       │
│  Aplicación distribuida con RabbitMQ para mensajería asíncrona          │
│                                                                         │
│  🔄 Componentes:                                                        │
│  • Producer: API REST que recibe pedidos                                │
│  • Payment Worker: Procesa pagos con retry automático                   │
│  • Email Worker: Envía notificaciones por email                         │
│                                                                         │
│  📮 Colas RabbitMQ:                                                     │
│  • payment-queue: Procesamiento de pagos                                │
│  • email-queue: Envío de emails                                         │
│  • dead-letter-queue: Mensajes que fallaron permanentemente             │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘

╔═══════════════════════════════════════════════════════════════════════════╗
║  BikeStore Async v1.0 - Powered by Spring Boot + RabbitMQ + Spring Retry ║
║               ● Conectado al servidor                                     ║
╚═══════════════════════════════════════════════════════════════════════════╝
```

## 🎨 Características Visuales

### Colores y Diseño
- **Gradientes modernos**: Azul y púrpura en botones y header
- **Cards con sombras**: Efecto de elevación en cada sección
- **Animaciones suaves**: Transiciones en hover y al mostrar mensajes
- **Responsive**: Se adapta a móviles y tablets
- **Dark mode en logs**: Fondo oscuro para mejor lectura

### Iconos y Emojis
- 🚴 Bicicleta - Logo del sistema
- 📦 Paquete - Crear pedidos
- 📊 Gráficas - Estadísticas
- 📝 Nota - Logs
- 📮 Buzón - Cola de pagos
- 📧 Email - Cola de emails
- ☠️ Calavera - Dead letter queue
- ✅ Check - Pedidos exitosos
- ℹ️ Info - Mensajes informativos
- ⚠️ Warning - Advertencias
- ❌ Error - Errores

### Interactividad
- **Formulario validado**: No permite envío vacío
- **Botones con feedback**: Loading spinner durante procesos
- **Log scrolleable**: Auto-scroll opcional
- **Stats animadas**: Escala al actualizar números
- **Conexión en tiempo real**: Indicador visual verde/rojo

## 📱 Responsive Design

### Desktop (> 768px)
```
┌─────────────────────────────────────────────────────┐
│  [Crear Pedido - Ancho completo]                    │
│  [Estadísticas en grid 4 columnas]                  │
│  [Log - Ancho completo]                             │
│  [Info - Ancho completo]                            │
└─────────────────────────────────────────────────────┘
```

### Mobile (< 768px)
```
┌──────────────┐
│ Crear Pedido │
├──────────────┤
│ Estadística  │
│ 1 columna    │
├──────────────┤
│ Log          │
├──────────────┤
│ Info         │
└──────────────┘
```

## 🔄 Flujo de Usuario

### 1. Usuario accede al front-end
```
http://localhost:8080/index.html
         ↓
  Verificación de conexión
         ↓
  Dashboard cargado
```

### 2. Usuario crea pedido
```
Ingresar detalles
       ↓
Clic en "Crear Pedido"
       ↓
POST /order (JSON)
       ↓
Respuesta del servidor
       ↓
Actualizar UI + Log
       ↓
Stats incrementadas
```

### 3. Usuario monitorea
```
Ver stats actualizadas
       ↓
Leer logs en tiempo real
       ↓
Verificar RabbitMQ Management
```

## 📊 Integración con Backend

### API Calls
```javascript
// Crear pedido
POST http://localhost:8080/order
Content-Type: application/json

{
  "details": "Bicicleta Mountain Bike 29"
}

// Health check
GET http://localhost:8080/
```

### CORS Habilitado
```java
@RestController
@CrossOrigin(origins = "*")
public class OrderController {
    // Permite peticiones desde el navegador
}
```

## 🎯 Testing del Front-end

### Checklist de Pruebas
- [ ] Abrir http://localhost:8080/index.html
- [ ] Ver indicador de conexión verde
- [ ] Crear pedido con detalles válidos
- [ ] Ver mensaje de éxito
- [ ] Verificar logs actualizados
- [ ] Ver stats incrementadas
- [ ] Hacer clic en "Actualizar Estadísticas"
- [ ] Hacer clic en "Limpiar Log"
- [ ] Toggle auto-scroll ON/OFF
- [ ] Probar en mobile (DevTools → Responsive)

## 🚀 URLs Importantes

### Aplicación
- **Dashboard Principal**: http://localhost:8080/index.html
- **Guía Rápida**: http://localhost:8080/quickstart.html
- **API Health**: http://localhost:8080/

### RabbitMQ
- **Management UI**: http://localhost:15672
- **API Overview**: http://localhost:15672/api/overview
- **Queues**: http://localhost:15672/#/queues

## 💡 Tips de Uso

1. **Mantén las 3 aplicaciones corriendo** para ver el flujo completo
2. **Monitorea los logs de las consolas** de los Workers mientras usas el front-end
3. **Abre RabbitMQ Management** en otra pestaña para ver las colas en tiempo real
4. **Prueba crear múltiples pedidos** para ver el procesamiento paralelo
5. **Observa la Dead Letter Queue** cuando algunos pagos fallen (50% probabilidad)

## 🎨 Personalización

Para personalizar colores, edita `styles.css`:
```css
:root {
    --primary-color: #2563eb;     /* Azul principal */
    --secondary-color: #7c3aed;   /* Púrpura secundario */
    --success-color: #10b981;     /* Verde éxito */
    --warning-color: #f59e0b;     /* Amarillo warning */
    --danger-color: #ef4444;      /* Rojo error */
}
```

## 📚 Recursos Adicionales

- **README.md**: Documentación completa del proyecto
- **quickstart.html**: Guía de inicio con verificación automática
- **start.sh**: Script para iniciar todo automáticamente (macOS)

---

**¡El front-end está listo para usar! 🎉**

