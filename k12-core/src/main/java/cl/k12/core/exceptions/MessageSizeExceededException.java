/**
 * $Id: MessageSizeExceededException.java 3009 2011-05-02 21:10:32Z john $
 */
package cl.k12.core.exceptions;

/**
 * @author john
 * Excepcion que es lanzada cuando se intenta manipular un mensaje demasiado grande
 * (o cuando un campo del mensaje es demasiado grande)
 */
public class MessageSizeExceededException extends MessageException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -6644068037284202747L;

	private String field;
	
	/**
	 * 
	 */
	public MessageSizeExceededException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public MessageSizeExceededException(String message, Throwable cause) {
		super(message, cause);
		// TODO Auto-generated constructor stub
	}

	/**
	 * @param message
	 */
	public MessageSizeExceededException(String message) {
		super(message);
		// TODO Auto-generated constructor stub
	}

	/**
	 * @param cause
	 */
	public MessageSizeExceededException(Throwable cause) {
		super(cause);
		// TODO Auto-generated constructor stub
	}

	public MessageSizeExceededException setField(String field) {
		this.field = field;
		return this;
	}
	/**
	 * @return the field
	 */
	public String getField() {
		return field;
	}
}
