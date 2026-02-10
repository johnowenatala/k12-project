/**
 * $Id: IllegalPageArgumentException.java 2206 2010-07-08 20:58:20Z raul $
 */
package cl.k12.core.exceptions;

/**
 * 
 */
public class IllegalPageArgumentException extends K12Exception {

	private static final long serialVersionUID = -406550717326032333L;

	/**
	 * 
	 */
	public IllegalPageArgumentException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public IllegalPageArgumentException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public IllegalPageArgumentException(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public IllegalPageArgumentException(Throwable cause) {
		super(cause);
	}
	
	

}
