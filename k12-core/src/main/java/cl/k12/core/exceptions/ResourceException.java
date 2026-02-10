package cl.k12.core.exceptions;

public class ResourceException extends K12Exception {

	private static final long serialVersionUID = -1405201740862927133L;

	public ResourceException(String message, Throwable cause) {
		super(message, cause);
	}

	public ResourceException(String message) {
		super(message);
	}

	public ResourceException(Throwable cause) {
		super(cause);
	}

}
