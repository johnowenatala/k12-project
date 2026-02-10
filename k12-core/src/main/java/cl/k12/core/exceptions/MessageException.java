/**
 * $Id: MessageException.java 3009 2011-05-02 21:10:32Z john $
 */
package cl.k12.core.exceptions;

/**
 * @author john
 * Clase base para excepciones relacionadas con mensajeria / email
 */
public class MessageException extends K12Exception {

	/**
	 * 
	 */
	private static final long serialVersionUID = 8763404284346059496L;

	/**
	 * 
	 */
	public MessageException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public MessageException(String message, Throwable cause) {
		super(message, cause);
		// TODO Auto-generated constructor stub
	}

	/**
	 * @param message
	 */
	public MessageException(String message) {
		super(message);
		// TODO Auto-generated constructor stub
	}

	/**
	 * @param cause
	 */
	public MessageException(Throwable cause) {
		super(cause);
		// TODO Auto-generated constructor stub
	}

}
