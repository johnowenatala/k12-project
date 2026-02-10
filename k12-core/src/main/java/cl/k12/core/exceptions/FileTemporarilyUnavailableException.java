package cl.k12.core.exceptions;

public class FileTemporarilyUnavailableException extends K12Exception {
	private static final long serialVersionUID = -92322225922774431L;

	public FileTemporarilyUnavailableException() {
		super();
	}

	public FileTemporarilyUnavailableException(String message, Throwable cause) {
		super(message, cause);
	}

	public FileTemporarilyUnavailableException(String message) {
		super(message);
	}

	public FileTemporarilyUnavailableException(Throwable cause) {
		super(cause);
	}

}
