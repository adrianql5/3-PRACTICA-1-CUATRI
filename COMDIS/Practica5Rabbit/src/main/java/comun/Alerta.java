// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package comun;

public class Alerta {
    private String idCliente;
    private String nombre;
    private String tipo; // "COMPRA" o "VENTA"
    private double umbral;
    private String colaNotificaciones;

    public Alerta(String idCliente, String nombre, String tipo, double umbral, String colaNotificaciones) {
        this.idCliente = idCliente;
        this.nombre = nombre;
        this.tipo = tipo;
        this.umbral = umbral;
        this.colaNotificaciones = colaNotificaciones;
    }

    public boolean seCumple(double precioActual) {
        if ("COMPRA".equalsIgnoreCase(tipo)) {
            // Alerta de compra: se dispara cuando el precio BAJA por debajo del umbral
            return precioActual <= umbral;
        } else if ("VENTA".equalsIgnoreCase(tipo)) {
            // Alerta de venta: se dispara cuando el precio SUBE por encima del umbral
            return precioActual >= umbral;
        }
        return false;
    }

    public String getIdCliente() { return idCliente; }

    public String getNombre() { return nombre; }

    public String getTipo() { return tipo; }

    public double getUmbral() { return umbral; }

    public String getColaNotificaciones() { return colaNotificaciones; }

}
