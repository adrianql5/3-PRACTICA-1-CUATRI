// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package comun;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interfaz remota que deben implementar los clientes para recibir
 * notificaciones del servidor dentro del modelo publica–suscribe.
 * El servidor hace "push" tanto de cotizaciones como de alertas cumplidas.
 */
public interface IntCliente extends Remote {

    /**
     * Notifica al cliente una actualización completa de las cotizaciones.
     * Este método lo invoca el servidor:
     * - Cuando el cliente se registra por primera vez, enviándole el estado inicial.
     * - Cada vez que se actualizan las cotizaciones y se distribuyen a todos los clientes registrados.
     *
     * @param cotizaciones Lista de cotizaciones actuales enviadas por el servidor.
     * @throws RemoteException Si ocurre un error en la comunicación RMI.
     */
    void notificarCotizaciones(List<Cotizacion> cotizaciones) throws RemoteException;

    /**
     * Notifica al cliente que una de sus alertas se ha cumplido.
     * Se invoca cuando:
     * - Una alerta registrada previamente cumple su condición.
     * - Una alerta recién creada ya coincide con la cotización en el momento de registrarla.
     *
     * @param alerta     La alerta que ha sido activada.
     * @param cotizacion La cotización que ha provocado que la alerta se cumpla.
     * @throws RemoteException Si ocurre un error en la comunicación RMI.
     */
    void notificarAlerta(Alerta alerta, Cotizacion cotizacion) throws RemoteException;
}

