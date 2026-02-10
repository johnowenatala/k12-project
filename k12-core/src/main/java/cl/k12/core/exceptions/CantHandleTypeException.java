/**
 * 
 */
package cl.k12.core.exceptions;

import cl.k12.core.model.Type;


/**
 * @author John Owen
 *
 */
public class CantHandleTypeException extends CoreException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4932377692600628508L;
	
	private Type type;

//	public CantHandleTypeException() {
//		super();
//	}

	public CantHandleTypeException(Type type) {
		this(type,"Cant handle type "+type);
	}
	public CantHandleTypeException(Type type, Throwable cause) {
		this(type,cause,"Cant handle type "+type);
	}
	
	protected CantHandleTypeException(Type type, String message) {
		super(message);
		this.type = type;
	}
	protected CantHandleTypeException(Type type, Throwable cause, String message) {
		super(message,cause);
		this.type = type;
	}
	
//	public CantHandleTypeException(String message, Throwable cause) {
//		super(message, cause);
//	}
//
//	public CantHandleTypeException(String message) {
//		super(message);
//	}
//
//	public CantHandleTypeException(Throwable cause) {
//		super(cause);
//	}
	
	public Type getType() {
		return type;
	}
}
