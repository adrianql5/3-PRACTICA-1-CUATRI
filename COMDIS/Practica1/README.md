# Práctica 1 - Juego de Bingo Multicast

Este proyecto implementa una versión sencilla del juego de Bingo utilizando Sockets Multicast en Java. Consta de un servidor que emite los números del bombo y clientes (jugadores) que escuchan y verifican sus cartones.

## Estructura del Proyecto

El código fuente se encuentra en el directorio raíz y consta de dos clases principales:

### 1. Servidor (`Servidor.java`)
El servidor es el encargado de gestionar la partida. Sus funciones principales son:
*   **Gestión del Grupo Multicast**: Se une al grupo `225.0.0.100` en el puerto `6789`.
*   **Emisión de Números (`HiloEmisor`)**:
    *   Genera un bombo con números del 1 al 90.
    *   Baraja los números aleatoriamente.
    *   Envía un número cada segundo al grupo multicast.
*   **Recepción de Mensajes (`HiloReceptor`)**:
    *   Escucha el grupo multicast esperando que algún cliente "cante bingo".
    *   Si recibe el mensaje "bingo", detiene la partida (`finPartida = true`).

### 2. Cliente (`Cliente.java`)
Cada instancia de `Cliente` representa un jugador. Sus funciones son:
*   **Generación de Cartón**: Crea aleatoriamente un cartón con 15 números únicos (del 1 al 90).
*   **Juego**:
    *   Se une al mismo grupo multicast que el servidor.
    *   Escucha los números enviados por el servidor.
    *   Verifica si el número recibido está en su cartón.
    *   Si completa el cartón (lista vacía), envía el mensaje "bingo" al grupo multicast y anuncia su victoria.
    *   Si recibe un mensaje "bingo" de otro jugador, termina su ejecución indicando que ha perdido.

## Lógica de Comunicación

La comunicación se realiza enteramente a través de Multicast (UDP):
*   **Dirección IP de Grupo**: `225.0.0.100`
*   **Puerto**: `6789`
*   **Protocolo**: Los mensajes son cadenas de texto simples (`String` convertidos a `byte[]`).
    *   **Números**: El servidor envía los números extraídos como cadenas (e.g., "05", "89").
    *   **Victoria**: El cliente ganador envía la cadena "bingo".

## Instrucciones de Uso

### Compilación
Para compilar el proyecto, asegúrate de tener el JDK instalado y ejecuta:

```bash
javac *.java
```

### Ejecución
1.  **Iniciar el Servidor**:
    ```bash
    java Servidor
    ```
    El servidor comenzará a emitir números una vez que se inicien los clientes (aunque en la implementación actual empieza inmediatamente al arrancar, por lo que se recomienda iniciar primero los clientes o modficar la lógica para esperar). *Nota: En la implementación actual, el `HiloEmisor` arranca nada más iniciarse el Servidor.*

2.  **Iniciar Clientes**:
    Abre tantas terminales como jugadores desees y ejecuta:
    ```bash
    java Cliente <NombreJugador>
    ```
    Ejemplo:
    ```bash
    java Cliente Adrian
    ```

El juego terminará cuando un cliente complete su cartón y envíe "bingo", momento en el cual el servidor y los demás clientes se detendrán.
