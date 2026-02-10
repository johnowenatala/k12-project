/**
 * 
 */
package cl.k12.core.exceptions;


/**
 * @author raul
 *
 */
public class CoreException extends K12Exception {

	private static final long serialVersionUID = -8088849203848899574L;

	/**
	 * 
	 */
	public CoreException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public CoreException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public CoreException(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public CoreException(Throwable cause) {
		super(cause);
	}
	
}
