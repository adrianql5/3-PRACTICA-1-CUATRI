package ontologia.impl;


import ontologia.*;

/**
* Protege name: Pujar
* @author OntologyBeanGenerator v4.1
* @version 2025/12/15, 17:07:58
*/
public class DefaultPujar implements Pujar {

  private static final long serialVersionUID = -597034710659319411L;

  private String _internalInstanceName = null;

  public DefaultPujar() {
    this._internalInstanceName = "";
  }

  public DefaultPujar(String instance_name) {
    this._internalInstanceName = instance_name;
  }

  public String toString() {
    return _internalInstanceName;
  }

   /**
   * Protege name: oferta
   */
   private float oferta;
   public void setOferta(float value) { 
    this.oferta=value;
   }
   public float getOferta() {
     return this.oferta;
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
