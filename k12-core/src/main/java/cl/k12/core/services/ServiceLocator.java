package cl.k12.core.services;

import org.apache.tapestry5.ioc.ObjectLocator;
import org.apache.tapestry5.ioc.ServiceResources;

/**
 * Este servicio es sólo un puente para poder obtener un {@link ServiceResources} o
 * un {@link ObjectLocator} pues a pesar de que éstos pueden ser inyectados en el 
 * constructor de cualquier servicio, en las páginas no puedes ser inyectados... :(
 * @author raul
 *
 */
public class ServiceLocator {

	private ObjectLocator locator;

	public ServiceLocator(ObjectLocator locator) {
		this.locator = locator;
	}

	public ObjectLocator getLocator() {
		return locator;
	}
}
