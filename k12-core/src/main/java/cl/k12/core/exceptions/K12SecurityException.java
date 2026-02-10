package cl.k12.core.exceptions;

public class K12SecurityException extends K12Exception {

	private static final long serialVersionUID = 554405439821108718L;

	public K12SecurityException() {
		super();
	}

	public K12SecurityException(String message, Throwable cause) {
		super(message, cause);
	}

	public K12SecurityException(String message) {
		super(message);
	}

	public K12SecurityException(Throwable cause) {
		super(cause);
	}

}
