package ontologia.impl;


import ontologia.*;

/**
* Protege name: Propuesta
* @author OntologyBeanGenerator v4.1
* @version 2025/12/15, 17:07:58
*/
public class DefaultPropuesta implements Propuesta {

  private static final long serialVersionUID = -597034710659319411L;

  private String _internalInstanceName = null;

  public DefaultPropuesta() {
    this._internalInstanceName = "";
  }

  public DefaultPropuesta(String instance_name) {
    this._internalInstanceName = instance_name;
  }

  public String toString() {
    return _internalInstanceName;
  }

   /**
   * Protege name: precio
   */
   private float precio;
   public void setPrecio(float value) { 
    this.precio=value;
   }
   public float getPrecio() {
     return this.precio;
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
