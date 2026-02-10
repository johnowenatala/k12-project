package cl.k12.core.extensions;

import org.apache.tapestry5.ioc.ServiceResources;

import cl.k12.core.services.LocalizedMessages;

public abstract class AbstractExtension implements Extension {

	protected LocalizedMessages localizedMessages;
	
	protected ServiceResources serviceResources;
	
	/**
	 * Crea una extension generica.
	 * Recibe un servicio de localizacion de mensajes.
	 * @param localizedMessages Servicio de localizacion de mensajes
	 * @param serviceResources
	 */
	public AbstractExtension(LocalizedMessages localizedMessages, 
			ServiceResources serviceResources) {
		this.localizedMessages = localizedMessages;
		this.serviceResources = serviceResources;
	}
	
	public final String getServiceId() {
		return serviceResources.getServiceId();
	}
	
	public String humanName() {
		return localizedMessages.forClass(getClass()).get("humanName");
	}

}
