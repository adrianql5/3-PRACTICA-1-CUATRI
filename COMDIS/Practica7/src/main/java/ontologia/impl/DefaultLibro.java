package ontologia.impl;


import ontologia.*;

/**
* Protege name: Libro
* @author OntologyBeanGenerator v4.1
* @version 2025/12/15, 17:07:58
*/
public class DefaultLibro implements Libro {

  private static final long serialVersionUID = -597034710659319411L;

  private String _internalInstanceName = null;

  public DefaultLibro() {
    this._internalInstanceName = "";
  }

  public DefaultLibro(String instance_name) {
    this._internalInstanceName = instance_name;
  }

  public String toString() {
    return _internalInstanceName;
  }

   /**
   * Protege name: titulo
   */
   private String titulo;
   public void setTitulo(String value) { 
    this.titulo=value;
   }
   public String getTitulo() {
     return this.titulo;
   }

   /**
   * Protege name: descripcion
   */
   private String descripcion;
   public void setDescripcion(String value) { 
    this.descripcion=value;
   }
   public String getDescripcion() {
     return this.descripcion;
   }

}
