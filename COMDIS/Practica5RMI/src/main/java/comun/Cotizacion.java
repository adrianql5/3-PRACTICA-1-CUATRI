// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package comun;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Cotizacion implements Serializable {

    /** Símbolo que identifica la acción o activo (por ejemplo, "AAPL", "BTC"). */
    private String simbolo;

    /** Nombre completo del activo correspondiente al símbolo. */
    private String nombre;

    /** Precio actual del activo en el momento de la cotización. */
    private double precio;

    /** Variación porcentual respecto al valor anterior. */
    private double variacion;

    /** Momento exacto en el que se registró esta cotización. */
    private LocalDateTime timestamp;

    // Constructor
    public Cotizacion(String simbolo, String nombre, double precio, double variacion) {
        this.simbolo = simbolo;
        this.nombre = nombre;
        this.precio = precio;
        this.variacion = variacion;
        this.timestamp = LocalDateTime.now();
    }

    // Getters
    public String getSimbolo() {
        return simbolo;
    }

    public String getNombre() {
        return nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public double getVariacion() {
        return variacion;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
