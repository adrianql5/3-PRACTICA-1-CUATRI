# Sistema de Subastas Multi-Agente (JADE)

Este proyecto implementa un sistema de subastas utilizando la metodología de agentes con el framework **JADE**. El sistema simula una **subasta de tipo inglesa (ascendente)** donde un agente vendedor ofrece un producto y múltiples agentes compradores pujan por él hasta que queda un único ganador o nadie está dispuesto a pagar el precio actual.

<img width="1921" height="1201" alt="image" src="https://github.com/user-attachments/assets/1ca67ffe-f9fc-4600-aa01-f65fd6810785" />


## 🤖 Agentes del Sistema

### 1. VendedorAgent
Es el encargado de iniciar y gestionar las subastas.
- **Rol:** Subastador.
- **Comportamiento Principal:** `SubastaBehaviour` (extiende `TickerBehaviour`), que ejecuta la lógica de la subasta periódicamente (cada 10 segundos).
- **Funciones:**
  - Buscar agentes compradores en el Directorio Facilitador (DF).
  - Enviar propuestas de precio (`CFP`).
  - Recibir pujas (`PROPOSE`).
  - Determinar el ganador y notificar los resultados.

### 2. CompradorAgent
Representa a los usuarios interesados en comprar artículos.
- **Rol:** Participante.
- **Comportamiento Principal:** `CyclicBehaviour` que escucha continuamente mensajes.
- **Funciones:**
  - Registrarse en el DF como servicio de tipo "subasta".
  - Configurar topes máximos de dinero para distintos artículos (vía GUI).
  - Responder automáticamente a las ofertas del vendedor si el precio está dentro de su límite.

---

## 🔄 Lógica de las Rondas

La subasta se organiza en **rondas** gestionadas por el `VendedorAgent` dentro de su comportamiento cíclico (`onTick()`).

1.  **Inicio de Subasta:** Se define un artículo, un precio inicial y un incremento fijo por ronda.
2.  **Ejecución de Ronda (onTick):**
    *   **Evaluación Previa:** Al inicio de cada tick (excepto el primero), el vendedor evalúa las respuestas recibidas en la ronda anterior.
    *   **Incremento de Precio:** Si hubo pujas, el precio actual se incrementa en la cantidad definida (`precioActual += incremento`).
    *   **Envío de Nuevas Ofertas:** Se envía un nuevo mensaje `CFP` con el nuevo precio a todos los compradores registrados.
3.  **Criterio de Finalización:**
    *   **Sin pujas:** Si en una ronda nadie envía una propuesta (`PROPOSE`), la subasta se cierra.
    *   **Un solo pujador:** Si solo queda un agente dispuesto a pagar el precio actual, se le declara ganador con el precio de la ronda *anterior* (el último precio aceptado válidamente).
    *   **Ganador:** El agente que se mantuvo en la subasta hasta el final (último en la lista `pujadoresRonda`).

---

## 📩 Protocolo de Mensajes (FIPA-ACL)

El sistema utiliza mensajes ACL (*Agent Communication Language*) estándar para la coordinación. A continuación se detalla el flujo de comunicación:

### 1. Call For Proposal (CFP) - `ACLMessage.CFP`
*   **Origen:** Vendedor
*   **Destino:** Todos los Compradores (encontrados en DF)
*   **Contenido:** `NombreArticulo;PrecioActual` (ej. `Libro;15.0`)
*   **Significado:** "El precio actual del artículo X es Y. ¿Alguien ofrece comprarlo?"

### 2. Propose (PROPOSE) - `ACLMessage.PROPOSE`
*   **Origen:** Comprador
*   **Destino:** Vendedor
*   **Contenido:** `Acepto: Precio`
*   **Condición:** El comprador responde con `PROPOSE` **solo si** el precio recibido en el CFP es menor o igual a su `topeMaximo` definido para ese artículo.
*   **Significado:** "Estoy dispuesto a pagar el precio Y por el artículo".

### 3. Accept Proposal (ACCEPT_PROPOSAL) - `ACLMessage.ACCEPT_PROPOSAL`
*   **Origen:** Vendedor
*   **Destino:** Comprador Ganador
*   **Contenido:** `Ganaste: NombreArticulo por €PrecioFinal`
*   **Cuándo se envía:** Al cerrar la subasta, al único agente que quedó como "Mejor Postor".
*   **Acción:** El comprador muestra una ventana emergente ("¡Subasta Ganada!").

### 4. Reject Proposal (REJECT_PROPOSAL) - `ACLMessage.REJECT_PROPOSAL`
*   **Origen:** Vendedor
*   **Destino:** Compradores Perdedores (que hayan participado al menos una vez)
*   **Contenido:** `Perdiste: NombreArticulo`
*   **Cuándo se envía:** Al cerrar la subasta, a todos los agentes que pujaron en algún momento pero no ganaron.
*   **Acción:** El comprador muestra una ventana emergente ("Perdiste").

---

## 🛠 Diagrama de Flujo Resumido

1.  **Vendedor** -> `CFP (Precio 10)` -> **Todos**
2.  **Comprador A** (Tope 20) -> `PROPOSE`
3.  **Comprador B** (Tope 12) -> `PROPOSE`
    *(Vendedor sube precio a 15)*
4.  **Vendedor** -> `CFP (Precio 15)` -> **Todos**
5.  **Comprador A** -> `PROPOSE`
6.  **Comprador B** -> *(Silencio / No responde porque 15 > 12)*
    *(Vendedor detecta solo 1 respuesta)*
7.  **Vendedor** -> `ACCEPT_PROPOSAL` -> **Comprador A**
8.  **Vendedor** -> `REJECT_PROPOSAL` -> **Comprador B**
