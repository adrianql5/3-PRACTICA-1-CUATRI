// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package comun;

public class Cotizacion {
    private String nombre;
    private double precio;
    private String variacion;
    private long timestamp;

    public Cotizacion(String nombre, double precio, String variacion) {
        this.nombre = nombre;
        this.precio = precio;
        this.variacion = variacion;
        this.timestamp = System.currentTimeMillis();
    }

    public String getNombre() { return nombre; }

    public double getPrecio() { return precio; }

    public String getVariacion() { return variacion; }

}
