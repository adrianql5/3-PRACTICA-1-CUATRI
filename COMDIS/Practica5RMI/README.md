# Práctica 5 RMI - Sistema de Alertas IBEX 35

Este proyecto implementa un sistema distribuido Cliente-Servidor utilizando **Java RMI (Remote Method Invocation)** que permite a los usuarios visualizar las cotizaciones del IBEX 35 en tiempo real y configurar alertas personalizadas cuando el valor de una acción alcanza cierto umbral.

El sistema sigue el modelo de diseño **Publica-Suscribe (Push)**, donde el servidor monitoriza activamente los cambios y notifica a los clientes interesados.

## 📋 Características

- **Arquitectura Cliente-Servidor**: Comunicación remota transparente mediante RMI.
- **Scraping en Tiempo Real**: El servidor obtiene los datos reales de la bolsa utilizando **Selenium WebDriver**.
- **Modelo Push**: Los clientes no necesitan sondear al servidor; reciben notificaciones asíncronas cuando:
  - Se actualizan las cotizaciones (difusión a todos los clientes).
  - Se cumple una alerta configurada (notificación unicast al cliente específico).
- **Interfaz Gráfica**: Cliente con GUI moderna basada en Swing y **FlatLaf**.
- **Gestión de Alertas**: Los usuarios pueden definir alertas (tipo "mayor que" o "menor que") sobre cualquier valor.

## 🛠️ Tecnologías

- **Java 25**: Lenguaje base (configurado en `build.gradle`).
- **Java RMI**: Middleware para la comunicación distribuida.
- **Selenium WebDriver**: Para la extracción de datos web (Web Scraping).
- **Gradle**: Sistema de construcción y gestión de dependencias.
- **FlatLaf**: Look and Feel para la interfaz gráfica.

## 📂 Estructura del Proyecto

El código fuente se encuentra en `src/main/java` y está organizado en tres paquetes:

### `comun`
Contiene las interfaces y clases compartidas por cliente y servidor (contrato RMI).
- `IntServidor`: Interfaz remota del servidor (registrar cliente, añadir alerta).
- `IntCliente`: Interfaz de callback del cliente (notificar cotizaciones, notificar alerta).
- `Alerta`, `Cotizacion`: Objetos de transferencia de datos (DTOs).

### `servidor`
Lógica del servidor.
- `Servidor`: Punto de entrada, inicia el registro RMI.
- `ImplServidor`: Implementación de `IntServidor`. Gestiona la lista de clientes y la comprobación de alertas.
- `Parser`: Clase encargada de navegar a la web de la bolsa y extraer la tabla de cotizaciones.

### `cliente`
Lógica del cliente y presentación.
- `Cliente`: Punto de entrada del cliente.
- `ImplCliente`: Implementación de `IntCliente` para recibir llamadas del servidor.
- `GUI`: Interfaz gráfica de usuario.

## 🚀 Ejecución

El proyecto utiliza Gradle. Asegúrate de tener el puerto **1099** (RMI registry) libre o configurable.

### 1. Iniciar el Servidor
El servidor debe iniciarse primero. Arrancará el registro RMI y el navegador (en modo headless) para obtener datos.

```bash
./gradlew servidor
```

### 2. Iniciar el Cliente
Puedes iniciar múltiples instancias del cliente en terminales separadas.

```bash
./gradlew cliente
```

## ⚠️ Requisitos del Sistema
- **Google Chrome** debe estar instalado en el sistema (para el driver de Selenium).
- Conexión a Internet (para acceder a los datos de bolsa).

## 👤 Autor
Adrián Quiroga Linares
