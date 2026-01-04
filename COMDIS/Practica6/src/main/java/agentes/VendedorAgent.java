package agentes;

import gui.VendedorGui;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.TickerBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.MessageTemplate;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class VendedorAgent extends Agent {

    private VendedorGui gui;
    private int contadorSubastas = 0;

    @Override
    protected void setup() {
        System.out.println("Vendedor iniciado: " + getLocalName());

        SwingUtilities.invokeLater(() -> {
            gui = new VendedorGui(this);
            gui.setVisible(true);
        });
    }

    public void iniciarSubasta(String articulo, double precioInicial, double incr) {
        contadorSubastas++;
        log("Iniciando subasta #" + contadorSubastas + ": " + articulo);
        addBehaviour(new SubastaBehaviour(articulo, precioInicial, incr, contadorSubastas));
    }

    public void log(String msg) {
        System.out.println("[VENDEDOR] " + msg);
        if (gui != null) {
            SwingUtilities.invokeLater(() -> gui.log(msg));
        }
    }

    @Override
    protected void takeDown() {
        if (gui != null) gui.dispose();
        System.out.println("Vendedor finalizado");
    }

    private AID[] buscarCompradores() {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("subasta");
        template.addServices(sd);

        try {
            DFAgentDescription[] result = DFService.search(this, template);
            AID[] compradores = new AID[result.length];
            for (int i = 0; i < result.length; i++) {
                compradores[i] = result[i].getName();
            }
            log("Compradores encontrados en DF: " + compradores.length);
            return compradores;
        } catch (FIPAException e) {
            log("Error al buscar compradores en DF: " + e.getMessage());
            e.printStackTrace();
            return new AID[0];
        }
    }

    private class SubastaBehaviour extends TickerBehaviour {

        private final String nombreArticulo;
        private double precioActual;
        private final double incremento;
        private final int subastaId;
        private final String conversationId;

        private List<AID> pujadoresRonda = new ArrayList<>();
        private List<AID> pujadoresTotales = new ArrayList<>();
        private AID mejorPostor = null;
        private int ronda = 0;


        public SubastaBehaviour(String articulo, double precioInicial, double incr, int id) {
            super(VendedorAgent.this, 10000); // Cada 1 segundo (alternamos fases)

            this.nombreArticulo = articulo;
            this.precioActual = precioInicial;
            this.incremento = incr;
            this.subastaId = id;
            this.conversationId = articulo;

            log("[#" + subastaId + "] Subasta creada: " + articulo +
                    " - Precio inicial: €" + precioInicial);
        }

        @Override
        protected void onTick() {
            ronda++;

            // Recibo pujas de la ronda anterior
            recibirPropuestas();

            // Después envío CFP para esta ronda
            if (ronda == 1) {
                log("[#" + subastaId + "] ════════ RONDA " + ronda + " ════════");
                log("[#" + subastaId + "] " + nombreArticulo + " - Precio: €" + precioActual);
                enviarCFP();
                return; // Salir sin evaluar en la primera ronda
            }

            // Evaluo los resultados de la ronda anterior
            log("[#" + subastaId + "] ════════ RONDA " + ronda + " ════════");

            mejorPostor = pujadoresRonda.get(pujadoresRonda.size() - 1);
            log("[#" + subastaId + "] Mejor postor: " + mejorPostor.getLocalName() + " a €" + precioActual);

            precioActual += incremento;
            log("[#" + subastaId + "] Precio: €" + precioActual);

            if (pujadoresRonda.isEmpty()) {
                log("[#" + subastaId + "] Sin pujas en ronda anterior. Cerrando subasta.");
                cerrarSubasta();
                stop();
                return;
            }
            else if (pujadoresRonda.size() == 1) {
                log("[#" + subastaId + "] Mejor postor: " + mejorPostor.getLocalName() + " a €" + precioActual);
                cerrarSubasta();
                stop();
                return;
            }



            // Envio CFP para la siguiente ronda
            pujadoresRonda.clear();
            enviarCFP();
        }

        private void enviarCFP() {
            // Creo el mensaje CFP con el artículo y el precio actual
            ACLMessage cfp = new ACLMessage(ACLMessage.CFP);
            cfp.setContent(nombreArticulo + ";" + precioActual);
            cfp.setConversationId(conversationId);

            // Busco compradores registrados en el DF
            AID[] compradores = buscarCompradores();

            if (compradores.length == 0) {
                log("[#" + subastaId + "] No se encontraron compradores registrados en el DF");
                return;
            }

            // Añdo todos los compradores como receptores
            for (AID comprador : compradores) {
                cfp.addReceiver(comprador);
            }

            //Envío el CFP
            send(cfp);
            log("[#" + subastaId + "] CFP enviado a " + compradores.length + " comprador(es)");
        }

        // Recibo propuestas de los compradores
        private void recibirPropuestas() {
            // Plantilla para filtrar mensajes propose
            MessageTemplate template = MessageTemplate.and(
                    MessageTemplate.MatchPerformative(ACLMessage.PROPOSE),
                    MessageTemplate.MatchConversationId(conversationId)
            );

            ACLMessage msg;
            int mensajesProcesados = 0;

            while ((msg = myAgent.receive(template)) != null) {
                AID remitente = msg.getSender();

                if (!pujadoresRonda.contains(remitente)) {
                    // Añdo al listado de pujadores de esta ronda al que envió la propuesta
                    pujadoresRonda.add(remitente);
                    mensajesProcesados++;
                    log("[#" + subastaId + "] Puja recibida de: " +
                            remitente.getLocalName() + " (Ronda " + ronda + ")");
                }

                if (!pujadoresTotales.contains(remitente)) {
                    // Añado al listado total de pujadores para despues poder notificar a todos aquellos que hubisen participado
                    pujadoresTotales.add(remitente);
                }
            }

            if (mensajesProcesados > 0) {
                log("[#" + subastaId + "] Procesados " + mensajesProcesados +
                        " mensaje(s) en esta recepción");
            }
        }

        private void cerrarSubasta() {
            if (mejorPostor == null) {
                log("[#" + subastaId + "] Subasta finalizada SIN GANADOR");
                return;
            }

            log("[#" + subastaId + "] GANADOR: " + mejorPostor.getLocalName() +
                    " - Precio final: €" + (precioActual - incremento));

            // Notifico al ganador y a los perdedores
            ACLMessage accept = new ACLMessage(ACLMessage.ACCEPT_PROPOSAL);
            accept.addReceiver(mejorPostor);
            accept.setConversationId(conversationId);
            accept.setContent("Ganaste: " + nombreArticulo + " por €" + (precioActual - incremento));
            send(accept);

            for (AID pujador : pujadoresTotales) {
                if (! pujador.equals(mejorPostor)) {
                    ACLMessage reject = new ACLMessage(ACLMessage.REJECT_PROPOSAL);
                    reject.addReceiver(pujador);
                    reject.setConversationId(conversationId);
                    reject.setContent("Perdiste: " + nombreArticulo);
                    send(reject);
                }
            }
        }
    }
}