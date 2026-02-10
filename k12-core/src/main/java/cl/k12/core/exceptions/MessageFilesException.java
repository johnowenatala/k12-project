/**
 * $Id: MessageFilesException.java 2016 2010-04-19 22:39:29Z reacuna $
 */
package cl.k12.core.exceptions;

/**
 * @author reacuna
 * 
 */
public class MessageFilesException extends K12RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 367410630850095451L;

	public MessageFilesException() {
		super();
	}

	public MessageFilesException(String message) {
		super(message);
	}

	public MessageFilesException(Throwable cause) {
		super(cause);
	}

	public MessageFilesException(String message, Throwable cause) {
		super(message, cause);
	}
}
