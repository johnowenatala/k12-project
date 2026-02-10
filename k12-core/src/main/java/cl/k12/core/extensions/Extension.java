package cl.k12.core.extensions;

import cl.k12.core.model.entities.ExtensionHeader;


/**
 * @author John Owen
 * @author Raúl Montes
 */
public interface Extension {

	/**
	 * Entrega el id del servicio de la extension
	 * @return
	 */
	public String getServiceId();
	
	/**
	 * Entrega la version de la extension
	 * @return
	 */
    public short version();

    /**
     * Entrega el nombre de la extension
     * @return
     */
    public String name();

    /**
     * Entrega el nombre "humanizado" de la extension
     * @return
     */
    public String humanName();

    /**
     * Entrega el encabezado representativo de esta extensión
     * @return
     */
    public ExtensionHeader getHeader();
    /**
     * TODO: implementar las dependencias
     */
    //public Set<Extension> getDependences();
}

