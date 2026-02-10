/**
 * 
 */
package cl.k12.core.exceptions;

import cl.k12.core.model.entities.ResourceType;


/**
 * @author raul
 *
 */
public class CantHandleResourceTypeException extends CantHandleTypeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -5749703275701314610L;

//	public CantHandleResourceTypeException() {
//		super();
//	}

	public CantHandleResourceTypeException(ResourceType type) {
		super(type,"Cant handle resource type "+type);
	}
	public CantHandleResourceTypeException(ResourceType type, Throwable cause) {
		super(type,cause,"Cant handle resource type "+type);
	}
	
//	public CantHandleResourceTypeException(String message, Throwable cause) {
//		super(message, cause);
//	}
//
//	public CantHandleResourceTypeException(String message) {
//		super(message);
//	}
//
//	public CantHandleResourceTypeException(Throwable cause) {
//		super(cause);
//	}
	
	
}
