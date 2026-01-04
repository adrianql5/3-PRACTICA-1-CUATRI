// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package servidor;

import comun.*;

import java.util.*;
import com.rabbitmq.client.*;
import com.google.gson.Gson;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeoutException;

public class Servidor {
    // Conexión a RabbitMQ
    private Connection connection;
    // Solo un canal para recibir y enviar
    private Channel canal;

    // Lista de alertas activas
    private final List<Alerta> alertasActivas = new CopyOnWriteArrayList<>();
    private final Gson gson = new Gson();
    private Parser parser;
    private static final String QUEUE_RECIBIR_ALERTAS = "alertas_entrantes";

    public Servidor() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setConnectionTimeout(10000);
        connection = factory.newConnection();

        // Solo un canal para todo
        canal = connection.createChannel();
        canal.queueDeclare(QUEUE_RECIBIR_ALERTAS, true, false, false, null);

        parser = new Parser();

        System.out.println("[Servidor] Iniciado correctamente");
        System.out.println("[Servidor] Escuchando alertas en cola: " + QUEUE_RECIBIR_ALERTAS);
    }

    // Escuchar alertas entrantes de los clientes
    public void escucharAlertas() throws IOException {
        // Callback para procesar cada mensaje recibido
        DeliverCallback onMensaje = (consumerTag, delivery) -> {
            try {
                String mensaje = new String(delivery.getBody(), StandardCharsets.UTF_8);
                System.out.println("Alerta recibida: " + mensaje);

                Alerta nuevaAlerta = gson.fromJson(mensaje, Alerta.class);

                if (validarAlerta(nuevaAlerta)) {
                    alertasActivas.add(nuevaAlerta);
                    System.out.println(" - Alerta de la empresa " +
                            nuevaAlerta.getNombre() + " registrada para el cliente " +
                            nuevaAlerta.getIdCliente());
                    System.out.println(" - Total alertas activas: " + alertasActivas.size());
                } else {
                    System.err.println(" - Alerta inválida rechazada");
                }

            } catch (Exception e) {
                System.err.println("Error procesando alerta: " + e.getMessage());
                e.printStackTrace();
            }
        };

        // Activa el consumidor en la cola, con autoAck=true
        canal.basicConsume(QUEUE_RECIBIR_ALERTAS, true, onMensaje, consumerTag -> {});

        System.out.println("Escuchando alertas...");
    }

    private boolean validarAlerta(Alerta alerta) {
        if (alerta == null) return false;
        if (alerta.getIdCliente() == null || alerta.getIdCliente().isEmpty()) return false;
        if (alerta.getNombre() == null || alerta.getNombre().isEmpty()) return false;
        if (alerta.getTipo() == null || (!alerta.getTipo().equalsIgnoreCase("COMPRA")
                && !alerta.getTipo().equalsIgnoreCase("VENTA"))) return false;
        if (alerta.getUmbral() <= 0) return false;
        if (alerta.getColaNotificaciones() == null || alerta.getColaNotificaciones().isEmpty()) return false;
        return true;
    }

    // Inicia el proceso de scraping periódico
    public void iniciarScraping() {
        Thread scraperThread = new Thread(() -> {
            System.out.println("Thread de scraping iniciado");

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    System.out.println("Iniciando ciclo de scraping...");

                    ArrayList<Cotizacion> cotizaciones = parser.obtenerCotizaciones();

                    if (cotizaciones == null || cotizaciones.isEmpty()) {
                        System.out.println(" - No se obtuvieron cotizaciones");
                    } else {
                        System.out.println(" - Obtenidas " + cotizaciones.size() + " cotizaciones");

                        for (Cotizacion cot : cotizaciones) {
                            if (cot != null && cot.getNombre() != null) {
                                System.out.println(" - " + cot.getNombre() + " = " + cot.getPrecio() + "€ (" + cot.getVariacion() + ")");
                                evaluarAlertas(cot);
                            }
                        }
                    }

                    System.out.println("Ciclo completado. Alertas activas: " + alertasActivas.size() + ". Esperando 60s...\n");

                    Thread.sleep(60000);

                } catch (InterruptedException e) {
                    System.out.println("[Thread de scraping interrumpido");
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("Error en ciclo de scraping: " + e.getMessage());
                    e.printStackTrace();
                    try {
                        Thread.sleep(10000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }

            System.out.println("[Servidor] Thread de scraping finalizado");
        });

        scraperThread.setName("ScraperThread");
        scraperThread.setDaemon(false);
        scraperThread.start();
    }

    private void evaluarAlertas(Cotizacion cotizacion) {
        if (cotizacion == null || cotizacion.getNombre() == null) {
            return;
        }

        List<Alerta> alertasAEliminar = new ArrayList<>();

        for (Alerta alerta : alertasActivas) {
            try {
                if (!alerta.getNombre().equalsIgnoreCase(cotizacion.getNombre())) {
                    continue;
                }

                // Verifico si se cumple la condición de la alerta
                if (alerta.seCumple(cotizacion.getPrecio())) {
                    System.out.println("\n¡ALERTA DISPARADA! " + alerta.getTipo() + " en " + alerta.getNombre() +
                            " (precio: " + cotizacion.getPrecio() + ", umbral: " + alerta.getUmbral() + ")" +
                            " para cliente " + alerta.getIdCliente());

                    // Notifico al cliente
                    notificarCliente(alerta, cotizacion);
                    alertasAEliminar.add(alerta);
                }
            } catch (Exception e) {
                System.err.println("Error evaluando alerta: " + e.getMessage());
                e.printStackTrace();
            }
        }

        if (!alertasAEliminar.isEmpty()) {
            // Elimino las alertas que ya se dispararon
            alertasActivas.removeAll(alertasAEliminar);
            System.out.println("Alertas eliminadas: " + alertasAEliminar.size() +
                    ". Alertas restantes: " + alertasActivas.size() + "\n");
        }
    }

    // Notifica al cliente que su alerta se ha disparado
    private void notificarCliente(Alerta alerta, Cotizacion cotizacion) {
        try {
            NotificacionAlerta notif = new NotificacionAlerta(alerta, cotizacion, System.currentTimeMillis());
            byte[] body = gson.toJson(notif).getBytes(StandardCharsets.UTF_8);

            // Usamos el mismo canal para publicar la notificación
            canal.basicPublish(
                    "", // default exchange
                    alerta.getColaNotificaciones(),
                    MessageProperties.PERSISTENT_TEXT_PLAIN,
                    body
            );

            System.out.println("Notificación publicada hacia cola: " +
                    alerta.getColaNotificaciones());

        } catch (IOException e) {
            System.err.println("Error enviando notificación: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void iniciar() throws IOException {
        escucharAlertas();
        iniciarScraping();

        System.out.println("\nSistema completamente iniciado");
        System.out.println("Presiona Ctrl+C para detener\n");
    }

    public void detener() {
        try {
            if (parser != null) {
                parser.cerrar();
            }

            if (canal != null && canal.isOpen()) {
                canal.close();
            }
            if (connection != null && connection.isOpen()) {
                connection.close();
            }
            System.out.println("[Servidor] Detenido correctamente");
        } catch (IOException | TimeoutException e) {
            System.err.println("[Servidor] Error al detener: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            Servidor servidor = new Servidor();

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nCerrando...");
                servidor.detener();
            }));

            servidor.iniciar();

        } catch (Exception e) {
            System.err.println("Error fatal: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
