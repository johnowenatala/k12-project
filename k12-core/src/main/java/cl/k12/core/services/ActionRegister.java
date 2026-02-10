package cl.k12.core.services;

import cl.k12.core.exceptions.CantCheckActionSecurityException;
import cl.k12.core.exceptions.K12SecurityException;
import cl.k12.core.model.Action;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.User;

public interface ActionRegister {
    
	/**
	 * Registra que el usuario <code>user</code> realizo la acci&oacute;n <code>action</code>
	 * relativa al recurso <code>resource</code> y los objetos <code>ojbects</code>
	 * @param user El usuario que quedara registrado que hizo la acci&oacute;n.
	 * @param action La acci&oacute;n realizada
	 * @param resource El recurso relacionado (puede ser <code>null</code>)
	 * @param objects Otros objetos relacionados
	 * @throws CantCheckActionSecurityException 
	 * @throws K12SecurityException Si no es posible cargar la extension asociada a la action
	 */
    public void register (User user, Action action, Resource resource, Object ... objects) throws CantCheckActionSecurityException;

//    public void register (ResourceExtension who, String action, Resource what, Date when);
//
//    public void register (ResourceExtension who, String action, Date when);

}

