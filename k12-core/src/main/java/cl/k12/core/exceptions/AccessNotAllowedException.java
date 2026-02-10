package cl.k12.core.exceptions;


public class AccessNotAllowedException extends K12SecurityException {
	
	private static final long serialVersionUID = 4671925577466553248L;
	
	public AccessNotAllowedException() {
		super();
	}

	public AccessNotAllowedException(String message, Throwable cause) {
		super(message, cause);
	}

	public AccessNotAllowedException(String message) {
		super(message);
	}

	public AccessNotAllowedException(Throwable cause) {
		super(cause);
	}
}
