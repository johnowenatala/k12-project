/**
 * $Id: ResourceNotFoundException.java 2437 2010-10-21 21:00:23Z john $
 */
package cl.k12.core.exceptions;

/**
 * @author john
 *
 */
public class ResourceNotFoundException extends K12Exception {

	private static final long serialVersionUID = -3781313078258536644L;

	public ResourceNotFoundException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public ResourceNotFoundException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public ResourceNotFoundException(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public ResourceNotFoundException(Throwable cause) {
		super(cause);
	}

}
