/**
 * $Id: AccessToResourceNotAllowedException.java 2222 2010-07-15 22:57:47Z raul $
 */
package cl.k12.core.exceptions;

/**
 * 
 */
public class AccessToResourceNotAllowedException extends K12SecurityException {

	private static final long serialVersionUID = 8620489736419148164L;

	/**
	 * 
	 */
	public AccessToResourceNotAllowedException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public AccessToResourceNotAllowedException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public AccessToResourceNotAllowedException(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public AccessToResourceNotAllowedException(Throwable cause) {
		super(cause);
	}
	
	

}
