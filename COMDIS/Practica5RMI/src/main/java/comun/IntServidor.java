// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package comun;

import java.rmi.*;

/**
 * Interfaz remota del servidor para el sistema basado en el modelo
 * publica–suscribe. El servidor realiza "push" de las actualizaciones de
 * cotizaciones y de las alertas registradas por los clientes. Por lo que
 * se puede entender que tanto el cliente como sus alertas están "suscritos"
 */

/**
 * Posibles mejoras (no las hago porque el enunciado no las especifica, cosa que
 * también me pasó en la práctica del chat y me restó):
 * - Implementar mecanismos de seguridad para evitar ingeniería inversa.
 * - Usar una base datos para persistencia de clientes y alertas.
 */

public interface IntServidor extends Remote {

    /**
     * Registra un nuevo cliente en el servidor.
     * Cuando un cliente se registra:
     * - Se le asigna un identificador único generado aleatoriamente.
     * - Se almacena su referencia remota en un mapa de clientes.
     * - Se crea una entrada en el hashmap de alertas asociada al cliente, inicialmente con una lista vacía.
     * - El servidor le envía las cotizaciones actuales.
     *
     * @param cliente Referencia remota al cliente que desea registrarse.
     * @return El identificador único asignado al cliente.
     * @throws RemoteException Si ocurre un error en la comunicación RMI.
     */
    String registrarCliente(IntCliente cliente) throws RemoteException;

    /**
     * Desregistra un cliente del servidor.
     * Al desregistrar un cliente:
     * - Se elimina su entrada del mapa de clientes.
     * - Se elimina también su lista de alertas en el hashmap correspondiente.
     *
     * @param idCliente Identificador único del cliente a desregistrar.
     * @throws RemoteException Si ocurre un error en la comunicación RMI.
     */
    void desregistrarCliente(String idCliente) throws RemoteException;

    /**
     * Añade una alerta para un cliente específico.
     * Cuando se añade una alerta:
     * - Se le asigna un identificador único generado aleatoriamente.
     * - Se incorpora a la lista de alertas del cliente en el hashmap de alertas.
     * - Si la condición de la alerta ya se cumple con la cotización actual,
     *       el servidor notifica inmediatamente al cliente.
     *
     * @param idCliente Identificador del cliente al que se asignará la nueva alerta.
     * @param alerta Objeto que contiene la configuración y condición de la alerta.
     * @return El identificador único asignado a la alerta.
     * @throws RemoteException Si ocurre un error en la comunicación RMI.
     */
    String añadirAlerta(String idCliente, Alerta alerta) throws RemoteException;

}
