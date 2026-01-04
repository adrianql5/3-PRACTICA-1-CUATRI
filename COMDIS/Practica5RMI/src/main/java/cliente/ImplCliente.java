// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package cliente;

import comun.*;
import javax.swing.*;
import java.rmi.RemoteException;
import java.util.List;
import java.rmi.server.UnicastRemoteObject;

public class ImplCliente extends UnicastRemoteObject implements IntCliente{
    private GUI gui;

    public ImplCliente(GUI gui) throws RemoteException {
        super();
        this.gui = gui;
    }

    public void setGUI(GUI gui) {
        this.gui = gui;
    }

    @Override
    public void notificarCotizaciones(List<Cotizacion> cotizaciones) throws RemoteException {
        if (gui != null) {
            SwingUtilities.invokeLater(() ->
                    gui.actualizarCotizaciones(cotizaciones));
        }
    }

    @Override
    public void notificarAlerta(Alerta alerta, Cotizacion cotizacion) throws RemoteException {
        if (gui != null) {
            SwingUtilities.invokeLater(() ->
                    gui.mostrarNotificacionAlerta(alerta, cotizacion));
        }
    }
}
