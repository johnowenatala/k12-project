package cl.k12.core.exceptions;

public class K12RuntimeException extends RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1950256549010944962L;

	public K12RuntimeException() {
		super();
	}

	public K12RuntimeException(String message) {
		super(message);
	}

	public K12RuntimeException(Throwable cause) {
		super(cause);
	}

	public K12RuntimeException(String message, Throwable cause) {
		super(message, cause);
	}

}
