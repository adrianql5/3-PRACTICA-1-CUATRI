# Práctica 5: Sistema de Alertas de Bolsa con RabbitMQ

Este proyecto implementa un sistema distribuido Cliente-Servidor para el seguimiento de cotizaciones de bolsa y gestión de alertas, utilizando **RabbitMQ** como middleware de mensajería asíncrona.

## Arquitectura del Sistema

El sistema consta de dos componentes principales comunicados a través de RabbitMQ:

### 1. Servidor (`Servidor.java`)
El servidor es el encargado de monitorear el mercado y gestionar las alertas de los clientes. Sus funciones principales son:

*   **Scraping de Datos**: Utiliza **Selenium** (`Parser.java`) para extraer periódicamente (cada 60 segundos) las cotizaciones del IBEX 35 en tiempo real desde la web de BME.
*   **Gestión de Alertas**: Mantiene una lista de alertas activas solicitadas por los clientes.
*   **Recepción de Alertas**: Escucha en la cola `alertas_entrantes` las peticiones de nuevas alertas enviadas por los clientes.
*   **Evaluación y Notificación**: En cada ciclo de scraping, evalúa si alguna cotización cumple las condiciones de las alertas activas. Si una alerta se dispara, envía una notificación directa a la cola privada del cliente correspondiente y elimina la alerta de la lista.

### 2. Cliente (`Cliente.java` / `ClienteApp.java`)
El cliente permite al usuario definir alertas sobre valores bursátiles. Sus funciones son:

*   **Interfaz de Usuario**: Proporciona una GUI (`GUI.java`) para visualizar notificaciones y crear nuevas alertas.
*   **Envío de Alertas**: Envía objetos `Alerta` serializados en JSON a la cola global `alertas_entrantes`.
*   **Recepción de Notificaciones**: Crea una cola temporal y exclusiva (`notificaciones-<UUID>`) al iniciarse para recibir las notificaciones del servidor cuando una alerta se cumple.

## Comunicación (Mensajes)

La comunicación se realiza mediante el intercambio de objetos JSON sobre RabbitMQ:

1.  **Alta de Alerta (Cliente -> Servidor)**:
    *   **Cola**: `alertas_entrantes`
    *   **Contenido**: Objeto `Alerta` (JSON) que contiene:
        *   `idCliente`: ID único del cliente.
        *   `nombre`: Nombre de la acción (ej. "INDITEX").
        *   `tipo`: "COMPRA" o "VENTA".
        *   `umbral`: Precio objetivo.
        *   `colaNotificaciones`: Nombre de la cola privada del cliente.

2.  **Notificación de Disparo (Servidor -> Cliente)**:
    *   **Cola**: `notificaciones-<UUID>` (Específica de cada cliente)
    *   **Contenido**: Objeto `NotificacionAlerta` (JSON) con los detalles de la alerta disparada y la cotización actual.

## Lógica de Alertas

*   **Alerta de COMPRA**: Se dispara si el precio actual es **menor o igual** (`<=`) al umbral definido. (El usuario quiere comprar barato).
*   **Alerta de VENTA**: Se dispara si el precio actual es **mayor o igual** (`>=`) al umbral definido. (El usuario quiere vender caro).

## Requisitos

*   Java Development Kit (JDK) 11 o superior.
*   **RabbitMQ Server** instalado y en ejecución en `localhost` (puerto estándar 5672).
*   Google Chrome (para el scraping con Selenium).
*   Gradle (para la gestión de dependencias y compilación).

## Ejecución

### 1. Iniciar RabbitMQ
Asegúrate de que el servicio de RabbitMQ está corriendo.
```bash
sudo systemctl start rabbitmq-server
# O ejecuta el contenedor docker
# docker run -d --hostname my-rabbit --name some-rabbit -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

### 2. Iniciar el Servidor
Ejecuta la clase `Servidor`.
```bash
./gradlew runServidor
# O desde tu IDE ejecutando main en servidor.Servidor
```
El servidor indicará que está escuchando alertas e iniciará el thread de scraping.

### 3. Iniciar el Cliente
Ejecuta la clase `ClienteApp`. Puedes iniciar múltiples instancias de clientes.
```bash
./gradlew runCliente
# O desde tu IDE ejecutando main en cliente.ClienteApp
```
Desde la interfaz gráfica podrás introducir el nombre de una empresa (tal cual aparece en el mercado continuo, ej: "BBVA"), el tipo de operación y el precio umbral.

## Estructura del Proyecto

*   `src/main/java/cliente`: Código del cliente y GUI.
*   `src/main/java/servidor`: Código del servidor y parser web.
*   `src/main/java/comun`: Clases compartidas (Modelos de datos: `Alerta`, `Cotizacion`).
