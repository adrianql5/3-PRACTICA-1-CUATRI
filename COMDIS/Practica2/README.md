# Práctica 2: Cálculo de Pi con Monte Carlo y Java RMI

Este proyecto implementa una aplicación distribuida utilizando Java RMI (Remote Method Invocation) para aproximar el valor de Pi mediante el método de Monte Carlo. El sistema consta de un servidor que ofrece un servicio de conteo de puntos válidos y clientes que solicitan este servicio.

## Estructura del Proyecto

El código fuente se encuentra en el directorio actual y se compone de los siguientes archivos:

*   **InterfazMontecarlo.java**: Define la interfaz remota `InterfazMontecarlo`. Declara el método `contarParesValidos(Integer numero)` que implementará el servidor.
*   **ImplMontecarlo.java**: Implementación de la interfaz remota. Contiene la lógica del método de Monte Carlo para contar cuántos puntos aleatorios caen dentro del círculo unitario.
*   **ServidorMontecarlo.java**: Programa servidor. Crea una instancia de `ImplMontecarlo`, la registra en el registro RMI (`rmiregistry`) y espera peticiones.
*   **ClienteMontecarlo.java**: Cliente simple (monohilo). Realiza una única petición al servidor para calcular una aproximación de Pi con `n` puntos.
    *   *Nota*: Este cliente asume que el servidor está escuchando en `localhost:1099`.
*   **ClienteMultihiloMontecarlo.java**: Cliente multihilo. Permite distribuir la carga de trabajo entre múltiples servidores RMI especificados por parámetros, calculando una media de las aproximaciones recibidas.

## Requisitos Previos

*   **Java Development Kit (JDK)** instalado y configurado en el PATH.

## Compilación

Para compilar todos los archivos fuente, abra una terminal en el directorio del proyecto y ejecute:

```bash
javac *.java
```

## Ejecución

Para ejecutar el sistema, necesitará iniciar el registro RMI, luego el servidor (o servidores) y finalmente el cliente.

### 1. Iniciar el Servidor

El servidor requiere dos argumentos: la dirección IP (o hostname) y el puerto.

Sintaxis:
```bash
java ServidorMontecarlo <ip> <puerto>
```

Ejemplo (en local):
```bash
java ServidorMontecarlo localhost 1099
```

> **Nota**: `ServidorMontecarlo` intenta crear su propio registro RMI (`LocateRegistry.createRegistry`). Si esto falla (por ejemplo, porque `rmiregistry` ya está corriendo externamente), el servidor continuará asumiendo que el registro ya existe.

### 2. Ejecutar el Cliente Simple

El cliente simple toma un argumento: el número de puntos totales (`n`) a usar para la simulación.

Sintaxis:
```bash
java ClienteMontecarlo <n>
```

Ejemplo:
```bash
java ClienteMontecarlo 10000
```
*Este cliente buscará el servicio en `rmi://localhost:1099/Montecarlo`.*

### 3. Ejecutar el Cliente Multihilo

El cliente multihilo permite consultar a múltiples servidores.

Sintaxis:
```bash
java ClienteMultihiloMontecarlo <n> <ip1> <puerto1> [ <ip2> <puerto2> ... ]
```

*   `n`: Número de puntos POR SERVIDOR (según implementación, o total repetido, en este caso `n` se pasa tal cual a cada hilo).

Ejemplo (usando un solo servidor en local):
```bash
java ClienteMultihiloMontecarlo 10000 localhost 1099
```

Ejemplo (usando dos servidores):
```bash
java ClienteMultihiloMontecarlo 10000 192.168.1.10 1099 192.168.1.11 1099
```

## Lógica del Método Monte Carlo

El método `contarParesValidos` genera `numero` puntos aleatorios `(x, y)` en el cuadrado `[0,1] x [0,1]`. Un punto se considera válido (dentro del cuarto de círculo unitario) si cumple `x² + y² <= 1`.

La aproximación de Pi se calcula en el cliente como:
`Pi = 4.0 * (Puntos Válidos / Puntos Totales)`
