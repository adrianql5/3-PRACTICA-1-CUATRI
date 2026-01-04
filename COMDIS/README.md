# COMDIS - Guía de Supervivencia (Realista)

> ⚠️ **LEER ANTES DE EMPEZAR**
>
> Este repositorio contiene las prácticas de COMDIS. Pero más importante que el código es este aviso: **No os dejéis pisar.**
>
> El profesor lleva 20 años sin actualizar los apuntes, no da enunciados por escrito y corrige según como se levante ese día. No tiene ningún sentido que tu nota dependa de criterios imaginarios que se inventa sobre la marcha. Si la mayoría se queja, igual cambian cosas, porque aunque "no es mal tío", sus métodos de evaluación son una broma de mal gusto.

---

## 💀 Bitácora de Prácticas y Criterios Absurdos

Aquí os dejo lo que me pasó a mí para que no os la líe igual.

### Práctica 1
* **Estado:** Irrelevante.
* **Comentario:** Ni la corrigió. No cuenta para nota. No perdáis tiempo aquí.

### Práctica 2: Cálculo de PI
* **Nota:** 9.5
* **Las trampas:**
    * **Semilla del Rand:** Si no inicializas la semilla, te cruje.
    * **Matemáticas:** Ojo aquí. La forma de calcular PI **NO** puede ser haciendo la media de los resultados de los servidores.
        * *Lo que él quiere:* Que sumes los puntos totales (`n`) de todos los servers y los puntos válidos de todos, y con esos totales calcules PI.
        * *Su lógica:* Si un server calcula 10M de puntos y otro 20M, no pueden tener el mismo peso en la media. Tiene razón, pero es tiquismiquis.

### Práctica 3: El Chat (La encerrona)
* **Nota:** 8.5 (Me bajó nota por chorradas estéticas)
* **La defensa:** Pregunta **TODO**.
    * Te va a preguntar cómo os organizasteis, qué BD usasteis.
    * **OJO:** A uno le pide explicar la interfaz del Server (sin mirar código) y al otro la del Cliente. Llevadlo memorizado.
* **Sus "criterios" (inventados sobre la marcha):**
    1.  **Notificaciones Offline:** Si envías algo a un desconectado, cuando se conecte le tiene que saltar un *popup*. Si ambos están online funciona, pero si no hace el popup al reconectar, se ralla muchísimo.
    2.  **Interfaz por Pestañas:** Tremenda gilipollez. Yo tenía un chat estilo WhatsApp (limpio, unificado). Él quiere que tengas **una pestaña diferente para cada amigo**. Le dije que no era realista y me soltó que "afectaba a la funcionalidad". Hacedle las pestañas feas y os dejará en paz.
    3.  **Seguridad (Pajerada histórica):** No lo pide en el enunciado, pero luego te dice que faltan mecanismos para evitar suplantación o cifrado. Dijo que "no contaba para nota" pero que era "para que nos diésemos cuenta". Spoiler: Sí cuenta, porque no me puso el 10.

### Práctica 4
* **Nota:** ~9
* **La pregunta trampa:** Me preguntó si el servidor modifica un objeto que le pasa el cliente, ¿el cliente ve los cambios?
    * **Respuesta:** SÍ (si es lo que devuelve el servidor y actualizas). Se lo dije mal y me penalizó.

### Práctica 5
* **Nota:** 10
* **Comentario:** Todo bien. Aquí no se le cruzaron los cables.

### Práctica 6: Interfaz
* **Nota:** 9.5 (Me robó 0.5 puntos por la cara)
* **El motivo:** Todo funcionaba perfecto, pero al colega **no le molaba mi interfaz** porque no usé tablas (`JTable`). Se ralló porque no era su estilo visual favorito y en vez de darme el punto entero, me dio la mitad.
* **Consejo:** Usad tablas feas de Java, es lo que le pone.

<img width="1921" height="1201" alt="image" src="https://github.com/user-attachments/assets/4398d714-41b4-4d25-abe0-1b824b7bb42d" />

### Práctica 7: Protocolo FIPA (El delirio final)
* **Nota:** 7
* **La historia:**
    * De la nada me mandó abrir un **PDF del año 2001** (en inglés) con un protocolo FIPA arcaico.
    * El protocolo obligaba a mandar 300 mensajes redundantes.
    * Le dije que no lo seguí a rajatabla porque era ineficiente y mi código funcionaba mejor y más rápido.
    * **Resultado:** Se picó muchísimo. Se puso a discutir que si el estándar, que si tal... En ninguna parte de su "enunciado" (4 frases mal tiradas en clase) dijo que fuera obligatorio usar ese protocolo exacto.
    * **Lo mejor:** Ni me mandó ejecutar el código. Me puso un 7 por discutirle la eficiencia y se quedó tan ancho.
* **Consejo:** Haced la ineficiencia que pide el PDF. No intentéis usar la lógica o mejorar el código, porque le sienta mal.

---

### Resumen Final
La asignatura no es difícil, pero **la evaluación es una lotería**. Haced exactamente lo que dice (aunque sea una estupidez ineficiente de hace 20 años), ponedle pestañas a todo y no le discutáis sobre protocolos obsoletos si queréis el sobresaliente. Suerte.
