/**
 * 
 */
package cl.k12.core.exceptions;

import cl.k12.core.model.entities.EmbeddedResourceType;


/**
 * @author John Owen
 *
 */
public class CantHandleEmbeddedResourceTypeException extends CantHandleTypeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -8094903398963633963L;
	
	public CantHandleEmbeddedResourceTypeException(EmbeddedResourceType type) {
		super(type,"Cant handle embedded resource type "+type);
	}
	public CantHandleEmbeddedResourceTypeException(EmbeddedResourceType type, Throwable cause) {
		super(type,cause,"Cant handle embedded resource type "+type);
	}
	
	
	
}
