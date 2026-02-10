package cl.k12.core.exceptions;

public class FileNotFoundException extends K12Exception {

	private static final long serialVersionUID = 8727846029828274325L;

	public FileNotFoundException() {
		super();
	}

	public FileNotFoundException(String message, Throwable cause) {
		super(message, cause);
	}

	public FileNotFoundException(String message) {
		super(message);
	}

	public FileNotFoundException(Throwable cause) {
		super(cause);
	}

}
