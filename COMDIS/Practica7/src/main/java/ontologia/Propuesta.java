package ontologia;



/**
* Protege name: Propuesta
* @author OntologyBeanGenerator v4.1
* @version 2025/12/15, 17:07:58
*/
public interface Propuesta extends jade.content.Concept {

   /**
   * Protege name: precio
   */
   public void setPrecio(float value);
   public float getPrecio();

   /**
   * Protege name: libro
   */
   public void setLibro(Libro value);
   public Libro getLibro();

}
