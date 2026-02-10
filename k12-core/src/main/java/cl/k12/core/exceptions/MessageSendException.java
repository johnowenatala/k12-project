/**
 * $Id: MessageSendException.java 2016 2010-04-19 22:39:29Z reacuna $
 */
package cl.k12.core.exceptions;

/**
 * @author reacuna
 *
 */
public class MessageSendException extends K12Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 3308147312609702312L;

	/**
	 * 
	 */
	public MessageSendException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public MessageSendException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public MessageSendException(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public MessageSendException(Throwable cause) {
		super(cause);
	}

}
