package agentes;

import gui.CompradorGui;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAException;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.lang.acl.ACLMessage;

import javax.swing.*;
import java.util.HashMap;
import java.util.Map;

public class CompradorAgent extends Agent {

    private CompradorGui gui;

    // Hashmap para almacenar los artículos por los que va a pujar y su tope máximo
    private Map<String, Double> pujas = new HashMap<>();

    // Constructor del agente en JADE
    @Override
    protected void setup() {
        System.out.println("Comprador iniciado: " + getLocalName());

        // Registro el agente en el Directory Facilitator
        registrarEnDF();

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
                        default -> log("Mensaje desconocido");
                    }
                } else {
                    // Suspendo el comportamiento hasta que llegue un nuevo mensaje
                    block();
                }
            }
        });
    }

    // Registrar al agente en el Directory Facilitator
    private void registrarEnDF() {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());

        ServiceDescription sd = new ServiceDescription();
        sd.setType("subasta");
        sd.setName("servicio-comprador");

        dfd.addServices(sd);

        try {
            DFService.register(this, dfd);
            log("Registrado en DF con servicio 'subasta'");
        } catch (FIPAException e) {
            log("ERROR al registrar en DF: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Proceso mensajes de tipo CFP
    private void procesarCFP(ACLMessage msg) {
        String contenido = msg.getContent(); // "libro;precio"
        String[] partes = contenido.split(";");

        if (partes.length != 2) return;

        String articulo = partes[0];
        double precio;

        try {
            precio = Double.parseDouble(partes[1]);
        } catch (NumberFormatException e) {
            return;
        }

        log("CFP: " + articulo + " a €" + precio + " [" + msg.getConversationId() + "]");

        // Verifico si estoy pujando por este artículo
        Double topeMaximo = pujas.get(articulo.toLowerCase());

        if (topeMaximo != null && precio <= topeMaximo) {
            // Envío la propuesta con conversationId = nombre del artículo
            ACLMessage propuesta = msg.createReply();
            propuesta.setPerformative(ACLMessage.PROPOSE);
            propuesta.setContent("Acepto: " + precio);
            propuesta.setConversationId(articulo); // CLAVE: usar nombre del artículo
            send(propuesta);

            log("PUJA ENVIADA: " + articulo + " por €" + precio);

        } else {
            if (topeMaximo == null) {
                log("Ignorado: " + articulo + " (no me interesa)");
            } else {
                log("No pujo: " + articulo + " (fuera de mi tope de €" + topeMaximo + ")");
            }
        }
    }

    // Si es un mensaje de aceptación
    private void procesarAceptacion(ACLMessage msg) {
        log("¡GANASTE! " + msg.getContent());
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(gui,
                        msg.getContent(),
                        "¡Subasta Ganada!",
                        JOptionPane.INFORMATION_MESSAGE)
        );
    }

    private void procesarRechazo(ACLMessage msg) {
        log(msg.getContent());
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(gui,
                        msg.getContent(),
                        "Perdiste",
                        JOptionPane.INFORMATION_MESSAGE)
        );
    }

    public void agregarPuja(String articulo, double tope) {
        pujas.put(articulo.toLowerCase(), tope);
        log("Configurado: " + articulo + " hasta €" + tope);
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

        if (gui != null) gui.dispose();
        System.out.println("Comprador finalizado");
    }
}