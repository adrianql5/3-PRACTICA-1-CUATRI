package ontologia;



/**
* Protege name: EsGanador
* @author OntologyBeanGenerator v4.1
* @version 2025/12/15, 17:07:58
*/
public interface EsGanador extends jade.content.Predicate {

   /**
   * Protege name: precioFinal
   */
   public void setPrecioFinal(float value);
   public float getPrecioFinal();

   /**
   * Protege name: ganador
   */
   public void setGanador(boolean value);
   public boolean getGanador();

   /**
   * Protege name: libro
   */
   public void setLibro(Libro value);
   public Libro getLibro();

}
