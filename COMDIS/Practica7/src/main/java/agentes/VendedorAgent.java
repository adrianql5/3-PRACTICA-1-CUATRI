package agentes;

import gui.VendedorGui;
import ontologia.SubastaOntology;
import ontologia.Propuesta;
import ontologia.EsGanador;
import ontologia.Libro;

import ontologia.impl.DefaultPropuesta;
import ontologia.impl.DefaultEsGanador;
import ontologia.impl.DefaultLibro;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;
import jade.content.lang.Codec;
import jade.content.lang.sl.SLCodec;
import jade.content.onto.Ontology;
import jade.content.onto.basic.Action;
import jade.content.ContentElement;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class VendedorAgent extends Agent {

    private VendedorGui gui;
    private int contadorSubastas = 0;

    // Ontología y codec
    private Codec codec = new SLCodec();
    private Ontology ontology = SubastaOntology.getInstance();

    @Override
    protected void setup() {
        // Registrar lenguaje y ontología
        getContentManager().registerLanguage(codec);
        getContentManager().registerOntology(ontology);

        System.out.println("Vendedor iniciado: " + getLocalName());

        SwingUtilities.invokeLater(() -> {
            gui = new VendedorGui(this);
            gui.setVisible(true);
        });
    }

    public int iniciarSubasta(String titulo, String descripcion, double precioInicial, double incr) {
        contadorSubastas++;
        log("Iniciando subasta #" + contadorSubastas + ": " + titulo + " - " + descripcion);
        addBehaviour(new SubastaBehaviour(titulo, descripcion, precioInicial, incr, contadorSubastas));
        return contadorSubastas;
    }

    public void log(String msg) {
        System.out.println("[VENDEDOR] " + msg);
        if (gui != null) {
            SwingUtilities.invokeLater(() -> gui.log(msg));
        }
    }

    @Override
    protected void takeDown() {
        if (gui != null)
            gui.dispose();
        System.out.println("Vendedor finalizado");
    }

    /**
     * Busca compradores interesados en un libro específico
     */
    private AID[] buscarCompradores(String tituloLibro) {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("subasta-" + tituloLibro.toLowerCase());
        template.addServices(sd);

        try {
            DFAgentDescription[] result = DFService.search(this, template);
            AID[] compradores = new AID[result.length];
            for (int i = 0; i < result.length; i++) {
                compradores[i] = result[i].getName();
            }
            log("Compradores interesados en '" + tituloLibro + "': " + compradores.length);
            return compradores;
        } catch (FIPAException e) {
            log("Error al buscar compradores en DF: " + e.getMessage());
            e.printStackTrace();
            return new AID[0];
        }
    }

    private class SubastaBehaviour extends TickerBehaviour {

        private final DefaultLibro libro;
        private double precioActual;
        private final double incremento;
        private final int subastaId;
        private final String conversationId;

        private List<AID> pujadoresRonda = new ArrayList<>();
        private List<AID> pujadoresTotales = new ArrayList<>();
        private AID mejorPostor = null;
        private int ronda = 0;

        public SubastaBehaviour(String titulo, String descripcion, double precioInicial, double incr, int id) {
            super(VendedorAgent.this, 10000);

            // Crear el objeto Libro de la ontología
            this.libro = new DefaultLibro();
            this.libro.setTitulo(titulo);
            this.libro.setDescripcion(descripcion);

            this.precioActual = precioInicial;
            this.incremento = incr;
            this.subastaId = id;
            this.conversationId = titulo;

            log("[#" + subastaId + "] Subasta creada: " + titulo +
                    " (" + descripcion + ") - Precio inicial: €" + precioInicial);
        }

        @Override
        protected void onTick() {
            ronda++;

            // Recibo pujas de la ronda anterior
            recibirPropuestas();

            // Después envío CFP para esta ronda
            if (ronda == 1) {
                log("[#" + subastaId + "] ════════ RONDA " + ronda + " ════════");
                log("[#" + subastaId + "] " + libro.getTitulo() + " - Precio: €" + precioActual);
                enviarCFP();
                return;
            }

            log("[#" + subastaId + "] ════════ RONDA " + ronda + " ════════");

            if (pujadoresRonda.isEmpty()) {
                log("[#" + subastaId + "] Sin pujas en ronda anterior. Cerrando subasta.");
                cerrarSubasta();
                stop();
                return;
            }

            mejorPostor = pujadoresRonda.get(pujadoresRonda.size() - 1);
            log("[#" + subastaId + "] Mejor postor: " + mejorPostor.getLocalName() + " a €" + precioActual);

            if (pujadoresRonda.size() == 1) {
                cerrarSubasta();
                stop();
                return;
            }

            precioActual += incremento;
            log("[#" + subastaId + "] Nuevo precio: €" + precioActual);

            pujadoresRonda.clear();
            enviarCFP();
        }

        private void enviarCFP() {
            AID[] compradores = buscarCompradores(libro.getTitulo());

            if (compradores.length == 0) {
                log("[#" + subastaId + "] No se encontraron compradores registrados en el DF");
                return;
            }

            // Crear Propuesta con el objeto Libro embebido
            DefaultPropuesta propuesta = new DefaultPropuesta();
            propuesta.setLibro(libro);
            propuesta.setPrecio((float) precioActual);

            try {
                // Crear mensaje CFP con contenido semántico
                ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
                cfp.setLanguage(codec.getName());
                cfp.setOntology(ontology.getName());
                cfp.setConversationId(conversationId);

                for (AID comprador : compradores) {
                    cfp.addReceiver(comprador);
                }

                // Envolver en Action para poder usar fillContent
                Action action = new Action(getAID(), propuesta);
                getContentManager().fillContent(cfp, action);
                send(cfp);

                log("[#" + subastaId + "] CFP enviado a " + compradores.length + " comprador(es) con ontología");

            } catch (Exception e) {
                log("[#" + subastaId + "] Error al crear CFP con ontología: " + e.getMessage());
                e.printStackTrace();
            }
        }

        private void recibirPropuestas() {
            MessageTemplate template = MessageTemplate.and(
                    MessageTemplate.MatchPerformative(ACLMessage.PROPOSE),
                    MessageTemplate.MatchConversationId(conversationId));

            ACLMessage msg;
            int mensajesProcesados = 0;

            while ((msg = myAgent.receive(template)) != null) {
                AID remitente = msg.getSender();

                try {
                    // Extraer contenido usando la ontología
                    ContentElement ce = getContentManager().extractContent(msg);
                    Propuesta propuestaRecibida = null;

                    if (ce instanceof Action) {
                        Action action = (Action) ce;
                        if (action.getAction() instanceof Propuesta) {
                            propuestaRecibida = (Propuesta) action.getAction();
                        }
                    }

                    if (propuestaRecibida != null && !pujadoresRonda.contains(remitente)) {
                        pujadoresRonda.add(remitente);
                        mensajesProcesados++;
                        log("[#" + subastaId + "] Puja recibida de: " +
                                remitente.getLocalName() + " por €" + propuestaRecibida.getPrecio() +
                                " (Ronda " + ronda + ")");
                    }

                    if (!pujadoresTotales.contains(remitente)) {
                        pujadoresTotales.add(remitente);
                    }

                } catch (Exception e) {
                    log("[#" + subastaId + "] Error al procesar propuesta: " + e.getMessage());
                }
            }

            if (mensajesProcesados > 0) {
                log("[#" + subastaId + "] Procesados " + mensajesProcesados +
                        " mensaje(s) en esta recepción");
            }
        }

        private void cerrarSubasta() {
            String ganadorNombre = (mejorPostor != null) ? mejorPostor.getLocalName() : "Ninguno";
            String estado = (mejorPostor != null) ? "Vendido" : "Sin vender";

            // Actualizar tabla en GUI
            if (gui != null) {
                SwingUtilities.invokeLater(() -> gui.actualizarSubasta(subastaId, estado, ganadorNombre));
            }

            if (mejorPostor == null) {
                log("[#" + subastaId + "] Subasta finalizada SIN GANADOR");
                return;
            }

            double precioFinal = precioActual;
            log("[#" + subastaId + "] GANADOR: " + mejorPostor.getLocalName() +
                    " - Precio final: €" + precioFinal);

            // Notificar al ganador usando el predicado EsGanador
            try {
                DefaultEsGanador resultadoGanador = new DefaultEsGanador();
                resultadoGanador.setLibro(libro);
                resultadoGanador.setPrecioFinal((float) precioFinal);
                resultadoGanador.setGanador(true);

                ACLMessage accept = new ACLMessage(ACLMessage.ACCEPT_PROPOSAL);
                accept.addReceiver(mejorPostor);
                accept.setConversationId(conversationId);
                accept.setLanguage(codec.getName());
                accept.setOntology(ontology.getName());

                // Los predicados se pueden enviar directamente con fillContent
                getContentManager().fillContent(accept, resultadoGanador);
                send(accept);

                // Notificar a los perdedores
                for (AID pujador : pujadoresTotales) {
                    if (!pujador.equals(mejorPostor)) {
                        DefaultEsGanador resultadoPerdedor = new DefaultEsGanador();
                        resultadoPerdedor.setLibro(libro);
                        resultadoPerdedor.setPrecioFinal((float) precioFinal);
                        resultadoPerdedor.setGanador(false);

                        ACLMessage reject = new ACLMessage(ACLMessage.REJECT_PROPOSAL);
                        reject.addReceiver(pujador);
                        reject.setConversationId(conversationId);
                        reject.setLanguage(codec.getName());
                        reject.setOntology(ontology.getName());

                        getContentManager().fillContent(reject, resultadoPerdedor);
                        send(reject);
                    }
                }

            } catch (Exception e) {
                log("[#" + subastaId + "] Error al notificar resultados: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}