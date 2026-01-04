// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package comun;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Alerta implements Serializable {
    /** Identificador único de la alerta (UUID). */
    private String idAlerta;

    /** Símbolo del activo al que pertenece la alerta (ej: "SAN", "TEF"). */
    private String simbolo;

    /** Tipo de alerta: COMPRA (precio < umbral) o VENTA (precio > umbral). */
    private TipoAlerta tipo;

    /** Valor umbral que determina cuándo la alerta debe activarse. */
    private double umbral;

    /** Fecha y hora de creación de la alerta. */
    private LocalDateTime fechaCreacion;


    public enum TipoAlerta {
        COMPRA,   // precio < umbral
        VENTA     // precio > umbral
    }

    // Constructores
    public Alerta(String idAlerta, String simbolo, TipoAlerta tipo, double umbral) {
        this.idAlerta = idAlerta;
        this.simbolo = simbolo;
        this.tipo = tipo;
        this.umbral = umbral;
        this.fechaCreacion = LocalDateTime.now();
    }


    public Alerta(String simbolo, TipoAlerta tipo, double umbral) {
        this(null, simbolo, tipo, umbral);
    }

    // Indica si la alerta debe activarse según el precio actual.
    public boolean seCumple(double precioActual) {
        if (tipo == TipoAlerta.COMPRA) {
            return precioActual < umbral;
        } else {
            return precioActual > umbral;
        }
    }

    // Getters
    public String getIdAlerta() {
        return idAlerta;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public TipoAlerta getTipo() {
        return tipo;
    }

    public double getUmbral() {
        return umbral;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    // Setters
    public void setIdAlerta(String idAlerta) {
        this.idAlerta = idAlerta;
    }


    // Métodos útiles
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Alerta alerta = (Alerta) o;
        return idAlerta != null && idAlerta.equals(alerta.idAlerta);
    }

    @Override
    public int hashCode() {
        return idAlerta != null ? idAlerta.hashCode() : 0;
    }

    public String getDescripcion() {
        String accion = tipo == TipoAlerta.COMPRA ? "Comprar si baja de" : "Vender si sube de";
        return String.format("%s: %s %.2f€", simbolo, accion, umbral);
    }

    public boolean esValida() {
        return simbolo != null && !simbolo.trim().isEmpty()
                && tipo != null
                && umbral > 0;
    }
}
