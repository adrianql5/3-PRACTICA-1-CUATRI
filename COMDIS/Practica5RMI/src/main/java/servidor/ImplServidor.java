// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package servidor;

import comun.*;
import java.rmi.RemoteException;
import java.util.*;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class ImplServidor extends UnicastRemoteObject implements IntServidor {
    // Hashmap de clientes
    private Map<String, IntCliente> clientes;

    // Hashmap de alertas
    private Map<String, List<Alerta>> alertasPorCliente;

    // Cotizaciones actuales
    private List<Cotizacion> cotizacionesActuales;

    // Parser para obtener datos de la web
    private Parser parser;

    public ImplServidor() throws RemoteException {
        super();
        clientes = new ConcurrentHashMap<>();
        alertasPorCliente = new ConcurrentHashMap<>();
        cotizacionesActuales = Collections.synchronizedList(new ArrayList<>());
        parser = new Parser();
    }

    @Override
    public String registrarCliente(IntCliente cliente) throws RemoteException {
        String idCliente = UUID.randomUUID().toString();
        clientes.put(idCliente, cliente);
        alertasPorCliente.put(idCliente, Collections.synchronizedList(new ArrayList<>()));
        System.out.println("Cliente registrado: " + idCliente);

        synchronized (cotizacionesActuales) {
            if (!cotizacionesActuales.isEmpty()) {
                notificarCotizacionesACliente(cliente, cotizacionesActuales);
            }
        }

        return idCliente;
    }


    private void notificarCotizacionesACliente(IntCliente cliente, List<Cotizacion> cotizaciones) {
        try {
            cliente.notificarCotizaciones(cotizaciones);
            System.out.println("Cotizaciones iniciales enviadas al nuevo cliente");
        } catch (RemoteException e) {
            System.err.println("Error al enviar cotizaciones iniciales: " + e.getMessage());
        }
    }

    @Override
    public void desregistrarCliente(String idCliente) throws RemoteException {
        clientes.remove(idCliente);
        alertasPorCliente.remove(idCliente);
        System.out.println("Cliente desregistrado: " + idCliente);
    }

    @Override
    public String añadirAlerta(String idCliente, Alerta alerta) throws RemoteException {
        List<Alerta> alertas = alertasPorCliente.get(idCliente);
        if (alertas != null) {
            String idAlerta = UUID.randomUUID().toString();
            alerta.setIdAlerta(idAlerta);
            alertas.add(alerta);
            System.out.println("Alerta añadida [" + idAlerta + "] para cliente: " + idCliente +
                    " - Símbolo: " + alerta.getSimbolo() + " - Tipo: " + alerta.getTipo() +
                    " - Umbral: " + alerta.getUmbral() + "€");
            return idAlerta;
        }
        System.err.println("Cliente no encontrado: " + idCliente);
        return null;
    }



    /**
     * Actualiza cotizaciones usando el Parser y verificar alertas
     * Este metodo se llama periódicamente
     */
    public void actualizarCotizaciones() {
        try {
            System.out.println("\n=== Actualizando cotizaciones desde web ===");

            ArrayList<Cotizacion> nuevasCotizaciones = parser.obtenerCotizaciones();

            if (nuevasCotizaciones != null && !nuevasCotizaciones.isEmpty()) {
                synchronized (cotizacionesActuales) {
                    this.cotizacionesActuales.clear();
                    this.cotizacionesActuales.addAll(nuevasCotizaciones);
                }

                System.out.println("Cotizaciones actualizadas: " + nuevasCotizaciones.size() + " valores");

                notificarCotizacionesATodosLosClientes(nuevasCotizaciones);

                verificarAlertas(nuevasCotizaciones);
            } else {
                System.err.println("No se pudieron obtener cotizaciones del parser");
            }

        } catch (Exception e) {
            System.err.println("Error al actualizar cotizaciones: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Notifica las cotizaciones actualizadas a todos los clientes conectados
     */
    private void notificarCotizacionesATodosLosClientes(List<Cotizacion> cotizaciones) {
        System.out.println("Notificando cotizaciones a " + clientes.size() + " cliente(s)...");

        List<String> clientesDesconectados = new ArrayList<>();

        for (Map.Entry<String, IntCliente> entry : clientes.entrySet()) {
            String idCliente = entry.getKey();
            IntCliente cliente = entry.getValue();

            try {
                cliente.notificarCotizaciones(cotizaciones);
                System.out.println("Cotizaciones enviadas a cliente: " + idCliente.substring(0, 8) + "...");
            } catch (RemoteException e) {
                System.err.println("Error al notificar cliente " + idCliente.substring(0, 8) + "...: " +
                        e.getMessage());
                clientesDesconectados.add(idCliente);
            }
        }

        // Limpiar clientes desconectados
        for (String idCliente : clientesDesconectados) {
            clientes.remove(idCliente);
            alertasPorCliente.remove(idCliente);
            System.out.println("Cliente desconectado eliminado: " + idCliente.substring(0, 8) + "...");
        }
    }



    /**
     * Verifica todas las alertas de todos los clientes contra las cotizaciones actuales
     * Las alertas que se cumplen son notificadas y eliminadas del servidor
     */
    private void verificarAlertas(List<Cotizacion> cotizaciones) {
        //Con esto paso de tener un arraylist de listas
        // a tener un hashmap que relaciona simbolo-cotizacion
        // se reduce la complejidad de búsqueda
        Map<String, Cotizacion> cotizacionesPorSimbolo = cotizaciones.stream()
                .collect(Collectors.toMap(
                        Cotizacion::getSimbolo, //Clave: simbolo
                        cotizacion -> cotizacion, //Valor: cotizacion
                        (c1, c2) -> c1)); //En caso de conflicto, quedarse con la primera

        int totalAlertasVerificadas = 0;
        int totalAlertasCumplidas = 0;

        // compruebo todas las alertas de todos los clientes
        for (Map.Entry<String, List<Alerta>> entry : alertasPorCliente.entrySet()) {
            String idCliente = entry.getKey();
            List<Alerta> alertas = entry.getValue();
            IntCliente cliente = clientes.get(idCliente);

            if (cliente == null) {
                continue;
            }

            List<Alerta> alertasCumplidas = new ArrayList<>();

            synchronized (alertas) {
                totalAlertasVerificadas += alertas.size();

                for (Alerta alerta : alertas) {
                    Cotizacion cotizacion = cotizacionesPorSimbolo.get(alerta.getSimbolo());

                    if (cotizacion != null) {
                        double precio = cotizacion.getPrecio();

                        if (alerta.seCumple(precio)) {
                            alertasCumplidas.add(alerta);
                            notificarClienteAlerta(cliente, alerta, cotizacion);
                            totalAlertasCumplidas++;
                        }
                    }
                }

                // Eliminar alertas cumplidas (desaparecen del servidor)
                if (!alertasCumplidas.isEmpty()) {
                    alertas.removeAll(alertasCumplidas);
                    System.out.println("Cliente " + idCliente.substring(0, 8) + "... - " +
                            "Alertas cumplidas y eliminadas: " + alertasCumplidas.size());
                }
            }
        }

        if (totalAlertasVerificadas > 0) {
            System.out.println("Total alertas verificadas: " + totalAlertasVerificadas +
                    " | Cumplidas: " + totalAlertasCumplidas);
        }
    }

    /**
     * Notifica a un cliente que una de sus alertas se ha cumplido
     * La alerta será eliminada del servidor después de esta notificación
     */
    private void notificarClienteAlerta(IntCliente cliente, Alerta alerta, Cotizacion cotizacion) {
        try {
            cliente.notificarAlerta(alerta, cotizacion);
            System.out.println("Alerta cumplida y notificada [" + alerta.getIdAlerta() + "]: " +
                    alerta.getSimbolo() + " " + alerta.getTipo() + " " + alerta.getUmbral() + "€ " +
                    "(Precio actual: " + cotizacion.getPrecio() + "€)");
        } catch (RemoteException e) {
            System.err.println("Error notificando alerta [" + alerta.getIdAlerta() + "]: " +
                    e.getMessage());
        }
    }

    //Cierro el parser al cerrar el servidor
    public void cerrar() {
        try {
            if (parser != null) {
                parser.cerrar();
            }
            System.out.println("Servidor cerrado correctamente");
        } catch (Exception e) {
            System.err.println("Error al cerrar el servidor: " + e.getMessage());
        }
    }
}
