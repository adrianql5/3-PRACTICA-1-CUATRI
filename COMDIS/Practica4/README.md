# Práctica 4: Servicios Web SOAP con JAX-WS

Este proyecto implementa un sistema Cliente-Servidor distribuido utilizando la tecnología Java API for XML Web Services (JAX-WS).
El sistema expone dos servicios web SOAP principales: una **Calculadora** con operaciones matemáticas avanzadas y un **Analizador de Textos**.

## Estructura del Proyecto

El código fuente se encuentra en el directorio `src/main/java`.

- **`Servidor.java`**: Publica los endpoints de los servicios web.
- **`Cliente.java`**: Aplicación de consola que consume los servicios web.
- **`calculadora/`**: Paquete que contiene la interfaz e implementación del servicio de calculadora.
- **`analizadorTextos/`**: Paquete que contiene la interfaz e implementación del servicio de análisis de textos.

## Funcionalidades

### 1. Servicio Calculadora (`/calculadora`)
Permite realizar operaciones matemáticas simples y complejas, así como cálculos estadísticos sobre listas de números.

**Operaciones Básicas:**
*   Suma, Resta, Multiplicación, División.

**Operaciones Avanzadas:**
*   Potencia (base^exponente).
*   Raíz Cuadrada.
*   Logaritmo Neperiano.

**Estadísticas (sobre una lista de enteros):**
*   **Máximo y Mínimo**: Encuentra el valor más alto y más bajo.
*   **Media**: Calcula el promedio aritmético.
*   **Mediana**: Encuentra el valor central de la lista ordenada.
*   **Moda**: Identifica el número que más se repite.
*   **Desviación Típica**: Calcula la dispersión de los datos respecto a la media.

### 2. Servicio Analizador de Textos (`/analizadortextos`)
Proporciona herramientas para el procesamiento y análisis de cadenas de texto.

**Funciones:**
*   **Contadores**:
    *   Palabras: Cuenta el número total de palabras.
    *   Caracteres: Cuenta el número total de caracteres.
    *   Frases: Cuenta el número de oraciones (delimitadas por `.`, `!`, `?`).
*   **Búsqueda**:
    *   Contar apariciones: Cuántas veces aparece una palabra específica.
    *   Palabra más usada: Encuentra la(s) palabra(s) con mayor frecuencia.
    *   Palabra menos usada: Encuentra la(s) palabra(s) con menor frecuencia.
*   **Modificación**:
    *   Reemplazar palabra: Sustituye todas las ocurrencias de una palabra por otra nueva.

> **Nota**: El analizador ignora mayúsculas/minúsculas y puntuación para los conteos de frecuencia y búsquedas para ofrecer resultados más precisos.

## Ejecución

Para ejecutar el proyecto, se deben iniciar primero el servidor y luego el cliente.

### Requisitos previos
*   Java Development Kit (JDK) instalado.
*   Conexión a red (localhost para pruebas locales).

### Paso 1: Iniciar el Servidor
Ejecute la clase `Servidor`.
Esto publicará los servicios en:
-   `http://localhost:8080/calculadora`
-   `http://localhost:8080/analizadortextos`

Verá el mensaje: `Servicios en ejecución.`

### Paso 2: Iniciar el Cliente
Una vez el servidor esté corriendo, ejecute la clase `Cliente` en una terminal separada.
El cliente se conectará automáticamente a los WSDL publicados y mostrará el menú principal.

### Paso 3: Uso
Siga las instrucciones en consola para navegar por el menú:
1.  Elija entre **Calculadora** o **Analizador de Textos**.
2.  Seleccione la operación deseada.
3.  Introduzca los datos solicitados (números o textos).

## Autor
**Adrián Quiroga Linares**
Copyright (c) 2025
