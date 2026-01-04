// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package comun;

public class NotificacionAlerta {
    private Alerta alerta;
    private Cotizacion cotizacion;
    private long timestamp;


    public NotificacionAlerta(Alerta alerta, Cotizacion cotizacion, long timestamp) {
        this.alerta = alerta;
        this.cotizacion = cotizacion;
        this.timestamp = timestamp;
    }

    public Alerta getAlerta() { return alerta; }

    public Cotizacion getCotizacion() { return cotizacion; }

    public long getTimestamp() { return timestamp; }

}
