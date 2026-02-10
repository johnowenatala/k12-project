/**
 * 
 */
package cl.k12.core.exceptions;

/**
 * @author raul
 *
 */
public class K12Exception extends Exception {

	private static final long serialVersionUID = -4807240500096400804L;

	/**
	 * 
	 */
	public K12Exception() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public K12Exception(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public K12Exception(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public K12Exception(Throwable cause) {
		super(cause);
	}

}
