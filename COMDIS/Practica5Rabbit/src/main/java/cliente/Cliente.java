// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package cliente;

import com.rabbitmq.client.*;
import com.google.gson.Gson;
import java.util.UUID;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import comun.*;

public class Cliente {
    // Conexión a RabbitMQ
    private Connection connection;
    // Canal para enviar y recibir mensajes
    private Channel canal;
    // Identificador único del cliente
    private final String clientId;
    // Cola personal para recibir notificaciones
    private String colaNotificaciones;
    // Gson para convertir a JSON
    private final Gson gson = new Gson();
    // Nombre de la cola donde el servidor escucha alertas
    private static final String QUEUE_ALERTAS = "alertas_entrantes";

    // Listener para la interfaz (notificaciones)
    private final List<Consumer<NotificacionAlerta>> notificationListeners = new CopyOnWriteArrayList<>();

    public Cliente() throws Exception {
        this.clientId = "cliente-" + UUID.randomUUID().toString().substring(0, 8);
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setConnectionTimeout(10000);
        connection = factory.newConnection();
        canal = connection.createChannel();
        colaNotificaciones = "notificaciones-" + clientId;
        canal.queueDeclare(colaNotificaciones, false, true, true, null);

        // Empieza a escuchar notificaciones
        escucharNotificaciones();
    }

    public String getClientId() {
        return clientId;
    }

    public String getColaNotificaciones() {
        return colaNotificaciones;
    }

    // Permite a la GUI escuchar notificaciones que le lleguen al cliente
    public void addNotificationListener(Consumer<NotificacionAlerta> listener) {
        if (listener != null) {
            notificationListeners.add(listener);
        }
    }

    public boolean crearAlerta(String nombre, String tipo, double umbral) throws IOException {
        // Validar entrada
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("✗ Nombre de valor inválido");
        }
        if (!"COMPRA".equalsIgnoreCase(tipo) && !"VENTA".equalsIgnoreCase(tipo)) {
            throw new IllegalArgumentException("✗ Tipo debe ser COMPRA o VENTA");
        }
        if (umbral <= 0) {
            throw new IllegalArgumentException("✗ Umbral debe ser mayor que 0");
        }

        // Creo el objeto Alerta con la cola de notificaciones del cliente
        Alerta alerta = new Alerta(clientId, nombre.trim().toUpperCase(), tipo.toUpperCase(),
                umbral, colaNotificaciones);

        // Convierto a JSON
        String mensaje = gson.toJson(alerta);

        // Envio al servidor la alerta
        canal.basicPublish(
                "",  // Default exchange
                QUEUE_ALERTAS,  // Cola donde el servidor está escuchando
                MessageProperties.PERSISTENT_TEXT_PLAIN,
                mensaje.getBytes(StandardCharsets.UTF_8)
        );

        // Indica éxito (para la interfaz)
        return true;
    }

    // Escuchar notificaciones que lleguen a la cola personal Y notificar a los listeners
    private void escucharNotificaciones() throws IOException {
        DeliverCallback callback = (consumerTag, delivery) -> {
            try {
                String mensaje = new String(delivery.getBody(), StandardCharsets.UTF_8);
                NotificacionAlerta notif = gson.fromJson(mensaje, NotificacionAlerta.class);
                for (Consumer<NotificacionAlerta> l : notificationListeners) {
                    try {
                        l.accept(notif);
                    } catch (Exception listenerEx) {
                        System.err.println("Error en listener de notificación: " + listenerEx.getMessage());
                    }
                }
            } catch (Exception e) {
                System.err.println("Error procesando notificación: " + e.getMessage());
                e.printStackTrace();
            }
        };

        canal.basicConsume(colaNotificaciones, true, callback, consumerTag -> {});
    }

    public void cerrar() {
        try {
            if (canal != null && canal.isOpen()) {
                canal.close();
            }
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
        } catch (IOException | TimeoutException e) {
            System.err.println("Error al cerrar: " + e.getMessage());
        }
    }
}
