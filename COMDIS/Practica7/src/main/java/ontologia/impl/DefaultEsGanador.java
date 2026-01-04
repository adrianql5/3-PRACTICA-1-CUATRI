package ontologia.impl;


import ontologia.*;

/**
* Protege name: EsGanador
* @author OntologyBeanGenerator v4.1
* @version 2025/12/15, 17:07:58
*/
public class DefaultEsGanador implements EsGanador {

  private static final long serialVersionUID = -597034710659319411L;

  private String _internalInstanceName = null;

  public DefaultEsGanador() {
    this._internalInstanceName = "";
  }

  public DefaultEsGanador(String instance_name) {
    this._internalInstanceName = instance_name;
  }

  public String toString() {
    return _internalInstanceName;
  }

   /**
   * Protege name: precioFinal
   */
   private float precioFinal;
   public void setPrecioFinal(float value) { 
    this.precioFinal=value;
   }
   public float getPrecioFinal() {
     return this.precioFinal;
   }

   /**
   * Protege name: ganador
   */
   private boolean ganador;
   public void setGanador(boolean value) { 
    this.ganador=value;
   }
   public boolean getGanador() {
     return this.ganador;
   }

   /**
   * Protege name: libro
   */
   private Libro libro;
   public void setLibro(Libro value) { 
    this.libro=value;
   }
   public Libro getLibro() {
     return this.libro;
   }

}
