package cl.k12.core.exceptions;

public class ResourceNameAlreadyPresentException extends CoreException {

	private static final long serialVersionUID = -5458249242069046576L;

	public ResourceNameAlreadyPresentException() {
		super();
	}

	public ResourceNameAlreadyPresentException(String message, Throwable cause) {
		super(message, cause);
	}

	public ResourceNameAlreadyPresentException(String message) {
		super(message);
	}

	public ResourceNameAlreadyPresentException(Throwable cause) {
		super(cause);
	}

}
