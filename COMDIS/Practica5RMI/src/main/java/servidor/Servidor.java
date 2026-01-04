// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package servidor;

import java.rmi.RemoteException;
import java.rmi.registry.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Servidor {
    private static final int PUERTO_RMI = 1099;
    private static final int INTERVALO_ACTUALIZACION = 60; // segundos

    public static void main(String[] args) {
        ImplServidor implServidor = null;
        ScheduledExecutorService scheduler = null;

        try {
            System.out.println("=========================================");
            System.out.println("            SERVIDOR IBEX-35             ");
            System.out.println("=========================================\n");

            // Crear la implementación del servidor
            implServidor = new ImplServidor();

            // Crear o obtener el registro RMI
            Registry registry = null;
            try {
                registry = LocateRegistry.createRegistry(PUERTO_RMI);
                System.out.println("Registro RMI creado en puerto " + PUERTO_RMI);
            } catch (RemoteException e) {
                System.out.println("Registro RMI ya existe, obteniendo referencia...");
                registry = LocateRegistry.getRegistry(PUERTO_RMI);
            }

            // Registrar el objeto remoto
            registry.rebind("Servidor", implServidor);
            System.out.println("Servidor registrado correctamente");
            System.out.println("Nombre del servicio: Servidor\n");


            // Crear un scheduler (programador de tareas) con 1 hilo
            scheduler = Executors.newScheduledThreadPool(1);

            System.out.println("Configurando actualizaciones automáticas cada " +
                    INTERVALO_ACTUALIZACION + " segundos\n");

            // Primera actualización: scraping inmediato al iniciar servidor
            System.out.println("Realizando primera actualización de cotizaciones...");
            final ImplServidor servidorFinal = implServidor;
            implServidor.actualizarCotizaciones(); // Llama al parser para obtener datos web


            // scheduleAtFixedRate: ejecuta una tarea repetidamente con periodo fijo
            //   1. Runnable (tarea a ejecutar)
            //   2. Retraso inicial (60 segundos)
            //   3. Periodo entre ejecuciones (60 segundos)
            //   4. Unidad de tiempo (SECONDS)
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    servidorFinal.actualizarCotizaciones();
                } catch (Exception e) {
                    System.err.println("Error en actualización automática: " + e.getMessage());
                    e.printStackTrace();
                }
            }, INTERVALO_ACTUALIZACION, INTERVALO_ACTUALIZACION, TimeUnit.SECONDS);

            System.out.println("Servidor en ejecución");
            System.out.println("Esperando conexiones de clientes...");
            System.out.println("Presiona Ctrl+C para detener el servidor\n");


            final ImplServidor servidorParaLimpiar = implServidor;
            final ScheduledExecutorService schedulerParaLimpiar = scheduler;

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n\nSeñal de apagado recibida...");
                System.out.println("Deteniendo actualizaciones automáticas...");

                if (schedulerParaLimpiar != null) {
                    schedulerParaLimpiar.shutdown();
                    try {
                        if (!schedulerParaLimpiar.awaitTermination(5, TimeUnit.SECONDS)) {
                            schedulerParaLimpiar.shutdownNow();
                        }
                    } catch (InterruptedException e) {
                        schedulerParaLimpiar.shutdownNow();
                    }
                }

                System.out.println("Cerrando recursos del servidor...");
                if (servidorParaLimpiar != null) {
                    servidorParaLimpiar.cerrar();
                }

                System.out.println("Servidor detenido correctamente");
                System.out.println("Adios!\n");
            }));

            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("Error fatal al iniciar el servidor: " + e.getMessage());
            e.printStackTrace();

            if (scheduler != null) {
                scheduler.shutdown();
            }
            if (implServidor != null) {
                implServidor.cerrar();
            }

            System.exit(1);
        }
    }
}
