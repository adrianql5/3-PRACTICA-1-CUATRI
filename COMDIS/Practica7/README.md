# Sistema de Subastas Multi-Agente con Ontologías (JADE)

Este proyecto implementa un sistema de subastas utilizando la metodología de agentes con el framework **JADE** y **ontologías** para la comunicación semántica entre agentes. El sistema simula una **subasta de tipo inglesa (ascendente)**.

## 🧠 Ontología del Sistema

La ontología `SubastaOntology` fue creada con **Protégé 3.4** y el plugin **OBG 4.1**.

### Estructura de la Ontología

```
ontologia/
├── SubastaOntology.java    # Vocabulario y registro
├── Libro.java              # Concepto: el producto
├── Propuesta.java          # Concepto: oferta de subasta
├── Pujar.java              # Acción: pujar por un libro
├── EsGanador.java          # Predicado: resultado de subasta
└── impl/
    ├── DefaultLibro.java
    ├── DefaultPropuesta.java
    ├── DefaultPujar.java
    └── DefaultEsGanador.java
```

### Conceptos (Concept)

| Concepto | Propiedades | Descripción |
|----------|-------------|-------------|
| `Libro` | `titulo: String`, `descripcion: String` | El producto que se subasta |
| `Propuesta` | `libro: Libro`, `precio: Float` | Oferta enviada en CFP/PROPOSE |

### Acciones (AgentAction)

| Acción | Propiedades | Descripción |
|--------|-------------|-------------|
| `Pujar` | `libro: Libro`, `oferta: Float` | Acción de realizar una puja |

### Predicados (Predicate)

| Predicado | Propiedades | Descripción |
|-----------|-------------|-------------|
| `EsGanador` | `libro: Libro`, `precioFinal: Float`, `ganador: Boolean` | Resultado de la subasta |

---

## � Explicación Detallada del Código de Ontología

### Arquitectura de la Ontología

La ontología sigue el patrón **Interfaz + Implementación** generado automáticamente por OBG (Ontology Bean Generator):

```
ontologia/
├── Libro.java           # Interfaz (extends Concept)
├── Propuesta.java       # Interfaz (extends Concept)
├── Pujar.java           # Interfaz (extends AgentAction)
├── EsGanador.java       # Interfaz (extends Predicate)
├── SubastaOntology.java # Registro y vocabulario
└── impl/
    ├── DefaultLibro.java       # Implementación concreta
    ├── DefaultPropuesta.java   # Implementación concreta
    ├── DefaultPujar.java       # Implementación concreta
    └── DefaultEsGanador.java   # Implementación concreta
```

### Tipos de Elementos en JADE Content Language

| Tipo | Clase Base | Uso |
|------|-----------|-----|
| **Concept** | `jade.content.Concept` | Representar entidades/objetos |
| **AgentAction** | `jade.content.AgentAction` | Representar acciones que un agente puede realizar |
| **Predicate** | `jade.content.Predicate` | Representar afirmaciones verdaderas o falsas |

### SubastaOntology.java - Registro de la Ontología

Este archivo es el **núcleo** de la ontología y realiza tres funciones críticas:

#### 1. Definición del Vocabulario

```java
// Constantes para nombres de slots/propiedades
public static final String LIBRO_TITULO = "titulo";
public static final String LIBRO_DESCRIPCION = "descripcion";
public static final String PROPUESTA_LIBRO = "libro";
public static final String PROPUESTA_PRECIO = "precio";
public static final String ESGANADOR_GANADOR = "ganador";
public static final String ESGANADOR_PRECIOFINAL = "precioFinal";
```

#### 2. Registro de Esquemas con Clases de Implementación

```java
// Conceptos
ConceptSchema libroSchema = new ConceptSchema(LIBRO);
add(libroSchema, ontologia.impl.DefaultLibro.class);  // ← Clase concreta

ConceptSchema propuestaSchema = new ConceptSchema(PROPUESTA);
add(propuestaSchema, ontologia.impl.DefaultPropuesta.class);

// Acciones
AgentActionSchema pujarSchema = new AgentActionSchema(PUJAR);
add(pujarSchema, ontologia.impl.DefaultPujar.class);

// Predicados
PredicateSchema esGanadorSchema = new PredicateSchema(ESGANADOR);
add(esGanadorSchema, ontologia.impl.DefaultEsGanador.class);
```

#### 3. Definición de Propiedades (Slots)

```java
// Propiedades simples (tipos primitivos)
libroSchema.add(LIBRO_TITULO, getSchema(BasicOntology.STRING), ObjectSchema.OPTIONAL);
propuestaSchema.add(PROPUESTA_PRECIO, getSchema(BasicOntology.FLOAT), ObjectSchema.OPTIONAL);

// Propiedades de objeto (referencias a otros conceptos)
propuestaSchema.add(PROPUESTA_LIBRO, libroSchema, ObjectSchema.OPTIONAL);  // Libro embebido
esGanadorSchema.add(ESGANADOR_LIBRO, libroSchema, ObjectSchema.OPTIONAL);  // Libro embebido
```

### Interfaces de Ontología

#### Libro.java (Concept)

```java
public interface Libro extends jade.content.Concept {
    void setTitulo(String value);
    String getTitulo();
    
    void setDescripcion(String value);
    String getDescripcion();
}
```

#### Propuesta.java (Concept)

```java
public interface Propuesta extends jade.content.Concept {
    void setPrecio(float value);
    float getPrecio();
    
    void setLibro(Libro value);  // Object Property → Libro embebido
    Libro getLibro();
}
```

#### Pujar.java (AgentAction)

```java
public interface Pujar extends jade.content.AgentAction {
    void setOferta(float value);
    float getOferta();
    
    void setLibro(Libro value);  // Object Property
    Libro getLibro();
}
```

#### EsGanador.java (Predicate)

```java
public interface EsGanador extends jade.content.Predicate {
    void setPrecioFinal(float value);
    float getPrecioFinal();
    
    void setGanador(boolean value);  // true = ganador, false = perdedor
    boolean getGanador();
    
    void setLibro(Libro value);  // Object Property
    Libro getLibro();
}
```

---

## 📩 Protocolo de Mensajes

| Mensaje ACL | Contenido Ontológico | Descripción |
|-------------|---------------------|-------------|
| **CFP** | `Action(Propuesta)` | Vendedor ofrece libro |
| **PROPOSE** | `Action(Propuesta)` | Comprador acepta participar |
| **ACCEPT_PROPOSAL** | `EsGanador(libro, precio, true)` | Notificar ganador |
| **REJECT_PROPOSAL** | `EsGanador(libro, precio, false)` | Notificar perdedor |

---

## 📨 Contenido Detallado de cada Mensaje ACL

### 1. CFP (Call For Proposals) - Vendedor → Compradores

El vendedor envía un CFP para iniciar/continuar una ronda de subasta.

**Contenido del mensaje:**
```
Action(
  actor: AID del vendedor,
  action: Propuesta(
    libro: Libro(titulo: "El Quijote", descripcion: "Edición 1605"),
    precio: 50.0
  )
)
```

**Código para CREAR el mensaje (VendedorAgent):**
```java
// Crear el objeto Libro
DefaultLibro libro = new DefaultLibro();
libro.setTitulo("El Quijote");
libro.setDescripcion("Edición 1605");

// Crear la Propuesta con el Libro embebido
DefaultPropuesta propuesta = new DefaultPropuesta();
propuesta.setLibro(libro);
propuesta.setPrecio(50.0f);

// Crear el mensaje ACL
ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
cfp.setLanguage(codec.getName());           // "fipa-sl"
cfp.setOntology(ontology.getName());        // "Subasta"
cfp.setConversationId(libro.getTitulo());
cfp.addReceiver(compradorAID);

// Envolver en Action y llenar contenido
Action action = new Action(getAID(), propuesta);
getContentManager().fillContent(cfp, action);
send(cfp);
```

**Código para LEER el mensaje (CompradorAgent):**
```java
ContentElement ce = getContentManager().extractContent(msg);

if (ce instanceof Action) {
    Action action = (Action) ce;
    if (action.getAction() instanceof Propuesta) {
        Propuesta propuesta = (Propuesta) action.getAction();
        
        // Extraer datos del Libro embebido
        Libro libro = propuesta.getLibro();
        String titulo = libro.getTitulo();           // "El Quijote"
        String descripcion = libro.getDescripcion(); // "Edición 1605"
        float precio = propuesta.getPrecio();        // 50.0
    }
}
```

---

### 2. PROPOSE - Comprador → Vendedor

El comprador responde con su puja si el precio está dentro de su tope.

**Contenido del mensaje:**
```
Action(
  actor: AID del comprador,
  action: Propuesta(
    libro: Libro(titulo: "El Quijote", descripcion: "Edición 1605"),
    precio: 50.0
  )
)
```

**Código para CREAR el mensaje (CompradorAgent):**
```java
// Crear propuesta de respuesta (reutilizando el Libro del CFP)
DefaultPropuesta respuesta = new DefaultPropuesta();
respuesta.setLibro(libro);  // El mismo Libro recibido en el CFP
respuesta.setPrecio(precio);

// Crear mensaje de respuesta
ACLMessage propuestaMsg = msg.createReply();  // Crea respuesta automática
propuestaMsg.setPerformative(ACLMessage.PROPOSE);
propuestaMsg.setLanguage(codec.getName());
propuestaMsg.setOntology(ontology.getName());

// Envolver en Action y enviar
Action action = new Action(getAID(), respuesta);
getContentManager().fillContent(propuestaMsg, action);
send(propuestaMsg);
```

**Código para LEER el mensaje (VendedorAgent):**
```java
ContentElement ce = getContentManager().extractContent(msg);

if (ce instanceof Action) {
    Action action = (Action) ce;
    if (action.getAction() instanceof Propuesta) {
        Propuesta propuestaRecibida = (Propuesta) action.getAction();
        
        AID pujador = msg.getSender();
        float precioPujado = propuestaRecibida.getPrecio();
        
        // Registrar puja válida
        pujadoresRonda.add(pujador);
    }
}
```

---

### 3. ACCEPT_PROPOSAL - Vendedor → Ganador

El vendedor notifica al ganador de la subasta.

**Contenido del mensaje:**
```
EsGanador(
  libro: Libro(titulo: "El Quijote", descripcion: "Edición 1605"),
  precioFinal: 75.0,
  ganador: true
)
```

**Código para CREAR el mensaje (VendedorAgent):**
```java
// Crear el predicado EsGanador
DefaultEsGanador resultadoGanador = new DefaultEsGanador();
resultadoGanador.setLibro(libro);
resultadoGanador.setPrecioFinal(75.0f);
resultadoGanador.setGanador(true);  // ← Es ganador

// Crear mensaje ACCEPT_PROPOSAL
ACLMessage accept = new ACLMessage(ACLMessage.ACCEPT_PROPOSAL);
accept.addReceiver(mejorPostor);
accept.setConversationId(conversationId);
accept.setLanguage(codec.getName());
accept.setOntology(ontology.getName());

// Los predicados se envían directamente (sin Action wrapper)
getContentManager().fillContent(accept, resultadoGanador);
send(accept);
```

**Código para LEER el mensaje (CompradorAgent):**
```java
ContentElement ce = getContentManager().extractContent(msg);

if (ce instanceof EsGanador) {
    EsGanador resultado = (EsGanador) ce;
    
    Libro libro = resultado.getLibro();
    String nombreLibro = libro.getTitulo();     // "El Quijote"
    float precioFinal = resultado.getPrecioFinal(); // 75.0
    boolean esGanador = resultado.getGanador();     // true
    
    // ¡Mostrar mensaje de victoria!
}
```

---

### 4. REJECT_PROPOSAL - Vendedor → Perdedores

El vendedor notifica a los perdedores de la subasta.

**Contenido del mensaje:**
```
EsGanador(
  libro: Libro(titulo: "El Quijote", descripcion: "Edición 1605"),
  precioFinal: 75.0,
  ganador: false
)
```

**Código para CREAR el mensaje (VendedorAgent):**
```java
// Crear el predicado EsGanador para perdedor
DefaultEsGanador resultadoPerdedor = new DefaultEsGanador();
resultadoPerdedor.setLibro(libro);
resultadoPerdedor.setPrecioFinal(75.0f);
resultadoPerdedor.setGanador(false);  // ← Es perdedor

// Crear mensaje REJECT_PROPOSAL
ACLMessage reject = new ACLMessage(ACLMessage.REJECT_PROPOSAL);
reject.addReceiver(pujador);
reject.setConversationId(conversationId);
reject.setLanguage(codec.getName());
reject.setOntology(ontology.getName());

// Enviar predicado directamente
getContentManager().fillContent(reject, resultadoPerdedor);
send(reject);
```

**Código para LEER el mensaje (CompradorAgent):**
```java
ContentElement ce = getContentManager().extractContent(msg);

if (ce instanceof EsGanador) {
    EsGanador resultado = (EsGanador) ce;
    
    Libro libro = resultado.getLibro();
    String nombreLibro = libro.getTitulo();     // "El Quijote"
    float precioFinal = resultado.getPrecioFinal(); // 75.0
    boolean esGanador = resultado.getGanador();     // false
    
    // Mostrar mensaje de derrota
}
```

---

## 🔄 Diferencia entre Action y Predicate

| Aspecto | Action (CFP/PROPOSE) | Predicate (ACCEPT/REJECT) |
|---------|---------------------|---------------------------|
| **Wrapper** | Requiere `Action` wrapper | Se envía directamente |
| **Contenido** | `Propuesta` (Concept) | `EsGanador` (Predicate) |
| **Uso** | Representar solicitudes/ofertas | Representar afirmaciones/resultados |
| **Extracción** | `((Action) ce).getAction()` | Directo: `(EsGanador) ce` |

## 🤖 Agentes del Sistema

### VendedorAgent
- Inicia y gestiona subastas
- Envía CFP con `Propuesta` (contiene `Libro` embebido)
- Recibe pujas y determina ganador
- Notifica resultados con predicado `EsGanador`

### CompradorAgent
- Se registra en el DF
- Recibe CFP y extrae información del `Libro`
- Envía `Propuesta` si el precio está dentro del tope
- Recibe `EsGanador` con el resultado

---

## 🖥️ Interfaces Gráficas

### VendedorGui
- **Tabla de Subastas**: ID, Libro, Descripción, Precio, Estado, Ganador
- **Formulario**: Título, Descripción, Precio inicial, Incremento
- **Log** de actividad

### CompradorGui
- **Tabla Libros de Interés**: Libros configurados con tope
- **Tabla Subastas Participadas**: Libro, Descripción, Precio, Estado
- **Log** de actividad

---

## 🛠 Ejecución

### Requisitos
- Java 17+
- Gradle

### Ejecutar el sistema

```bash
./gradlew runSubasta
```

Esto inicia:
- 1 vendedor (`vendedor1`)
- 3 compradores (`comprador1`, `comprador2`, `comprador3`)

---

## 📁 Estructura del Proyecto

```
src/main/java/
├── agentes/
│   ├── VendedorAgent.java
│   └── CompradorAgent.java
├── gui/
│   ├── VendedorGui.java
│   └── CompradorGui.java
└── ontologia/
    ├── SubastaOntology.java
    ├── Libro.java
    ├── Propuesta.java
    ├── Pujar.java
    ├── EsGanador.java
    └── impl/
        └── [Implementaciones Default]
```

---

## 🔧 Regenerar la Ontología

1. Abrir `SubastaOntology.pprj` en Protégé 3.4
2. Modificar clases/slots
3. Usar OBG para generar beans
4. **Importante**: Modificar `SubastaOntology.java` para usar clases `impl`
