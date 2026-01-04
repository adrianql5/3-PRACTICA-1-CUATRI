package agentes;

import gui.CompradorGui;
import ontologia.SubastaOntology;
import ontologia.Propuesta;
import ontologia.EsGanador;
import ontologia.Libro;
import ontologia.impl.DefaultPropuesta;
import ontologia.impl.DefaultLibro;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.content.lang.Codec;
import jade.content.lang.sl.SLCodec;
import jade.content.onto.Ontology;
import jade.content.onto.basic.Action;
import jade.content.ContentElement;

import javax.swing.*;
import java.util.HashMap;
import java.util.Map;

public class CompradorAgent extends Agent {

    private CompradorGui gui;

    // Ontología y codec
    private Codec codec = new SLCodec();
    private Ontology ontology = SubastaOntology.getInstance();

    // Hashmap para almacenar los libros por los que va a pujar y su tope máximo
    private Map<String, Double> pujas = new HashMap<>();

    @Override
    protected void setup() {
        // Registrar lenguaje y ontología
        getContentManager().registerLanguage(codec);
        getContentManager().registerOntology(ontology);

        System.out.println("Comprador iniciado: " + getLocalName());

        SwingUtilities.invokeLater(() -> {
            gui = new CompradorGui(this);
            gui.setVisible(true);
        });

        // Defino un comportamiento cíclico para procesar mensajes entrantes
        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();

                if (msg != null) {
                    switch (msg.getPerformative()) {
                        case ACLMessage.CFP -> procesarCFP(msg);
                        case ACLMessage.ACCEPT_PROPOSAL -> procesarAceptacion(msg);
                        case ACLMessage.REJECT_PROPOSAL -> procesarRechazo(msg);
                        default -> log("Mensaje desconocido: " + msg.getPerformative());
                    }
                } else {
                    block();
                }
            }
        });
    }

    /**
     * Registra interés en un libro específico en el DF
     */
    private void registrarInteresEnDF(String tituloLibro) {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());

        ServiceDescription sd = new ServiceDescription();
        sd.setType("subasta-" + tituloLibro.toLowerCase());
        sd.setName("comprador-" + tituloLibro.toLowerCase());

        dfd.addServices(sd);

        try {
            // Primero intentamos modificar el registro existente
            DFAgentDescription[] existing = DFService.search(this, dfd);
            if (existing.length == 0) {
                DFService.register(this, dfd);
            } else {
                DFService.modify(this, dfd);
            }
            log("Registrado interés en DF para: " + tituloLibro);
        } catch (FIPAException e) {
            // Si falla modificar, intentamos registrar
            try {
                DFService.register(this, dfd);
                log("Registrado interés en DF para: " + tituloLibro);
            } catch (FIPAException e2) {
                log("ERROR al registrar interés en DF: " + e2.getMessage());
            }
        }
    }

    private void procesarCFP(ACLMessage msg) {
        try {
            // Extraer contenido usando la ontología
            ContentElement ce = getContentManager().extractContent(msg);
            Propuesta propuesta = null;

            if (ce instanceof Action) {
                Action action = (Action) ce;
                if (action.getAction() instanceof Propuesta) {
                    propuesta = (Propuesta) action.getAction();
                }
            }

            if (propuesta == null) {
                log("Error: No se pudo extraer la propuesta del mensaje");
                return;
            }

            // Obtener datos del Libro embebido en la Propuesta
            Libro libro = propuesta.getLibro();
            String titulo = libro.getTitulo();
            String descripcion = libro.getDescripcion();
            float precio = propuesta.getPrecio();

            log("CFP recibido: " + titulo + " (" + descripcion + ") a €" + precio);

            // Actualizar tabla de subastas en GUI
            if (gui != null) {
                SwingUtilities.invokeLater(
                        () -> gui.agregarSubasta(titulo, descripcion != null ? descripcion : "", precio, "En curso"));
            }

            // Verifico si estoy pujando por este libro (ya debería estar registrado si
            // llegó el CFP)
            Double topeMaximo = pujas.get(titulo.toLowerCase());

            if (topeMaximo != null && precio <= topeMaximo) {
                // Crear propuesta de respuesta usando la ontología
                DefaultPropuesta respuesta = new DefaultPropuesta();
                respuesta.setLibro(libro);
                respuesta.setPrecio(precio);

                ACLMessage propuestaMsg = msg.createReply();
                propuestaMsg.setPerformative(ACLMessage.PROPOSE);
                propuestaMsg.setConversationId(titulo);
                propuestaMsg.setLanguage(codec.getName());
                propuestaMsg.setOntology(ontology.getName());

                // Envolver en Action para poder usar fillContent
                Action action = new Action(getAID(), respuesta);
                getContentManager().fillContent(propuestaMsg, action);
                send(propuestaMsg);

                log("PUJA ENVIADA: " + titulo + " por €" + precio);

            } else {
                if (topeMaximo == null) {
                    log("Ignorado: " + titulo + " (no me interesa)");
                } else {
                    log("No pujo: " + titulo + " (fuera de mi tope de €" + topeMaximo + ")");
                }
            }

        } catch (Exception e) {
            log("Error al procesar CFP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void procesarAceptacion(ACLMessage msg) {
        try {
            // Extraer el predicado EsGanador
            ContentElement ce = getContentManager().extractContent(msg);

            if (ce instanceof EsGanador) {
                EsGanador resultado = (EsGanador) ce;

                Libro libro = resultado.getLibro();
                final String nombreLibro = libro.getTitulo();
                final float precioFinal = resultado.getPrecioFinal();

                String mensaje = "¡GANASTE! " + nombreLibro + " por €" + precioFinal;
                log(mensaje);

                // Actualizar tabla
                if (gui != null) {
                    SwingUtilities.invokeLater(() -> {
                        gui.actualizarEstadoSubasta(nombreLibro, "¡GANADA!");
                        JOptionPane.showMessageDialog(gui,
                                "Has ganado la subasta de: " + nombreLibro +
                                        "\nPrecio final: €" + precioFinal,
                                "¡Subasta Ganada!",
                                JOptionPane.INFORMATION_MESSAGE);
                    });
                }
            }

        } catch (Exception e) {
            log("Error al procesar aceptación: " + e.getMessage());
        }
    }

    private void procesarRechazo(ACLMessage msg) {
        try {
            // Extraer el predicado EsGanador
            ContentElement ce = getContentManager().extractContent(msg);

            if (ce instanceof EsGanador) {
                EsGanador resultado = (EsGanador) ce;

                Libro libro = resultado.getLibro();
                final String nombreLibro = libro.getTitulo();
                final float precioFinal = resultado.getPrecioFinal();

                String mensaje = "Perdiste: " + nombreLibro + " (vendido a €" + precioFinal + ")";
                log(mensaje);

                // Actualizar tabla
                if (gui != null) {
                    SwingUtilities.invokeLater(() -> {
                        gui.actualizarEstadoSubasta(nombreLibro, "Perdida");
                        JOptionPane.showMessageDialog(gui,
                                "Has perdido la subasta de: " + nombreLibro +
                                        "\nPrecio final: €" + precioFinal,
                                "Subasta Perdida",
                                JOptionPane.INFORMATION_MESSAGE);
                    });
                }
            }

        } catch (Exception e) {
            log("Error al procesar rechazo: " + e.getMessage());
        }
    }

    /**
     * Agrega un libro a la lista de interés y lo registra en el DF
     */
    public void agregarPuja(String libro, double tope) {
        pujas.put(libro.toLowerCase(), tope);
        log("Configurado: " + libro + " hasta €" + tope);

        // Registrar interés en el DF para que el vendedor nos encuentre
        registrarInteresEnDF(libro);
    }

    public void log(String msg) {
        System.out.println("[" + getLocalName().toUpperCase() + "] " + msg);
        if (gui != null) {
            SwingUtilities.invokeLater(() -> gui.log(msg));
        }
    }

    @Override
    protected void takeDown() {
        try {
            DFService.deregister(this);
            log("Des-registrado del DF");
        } catch (FIPAException e) {
            log("ERROR al des-registrar del DF: " + e.getMessage());
        }

        if (gui != null)
            gui.dispose();
        System.out.println("Comprador finalizado");
    }
}