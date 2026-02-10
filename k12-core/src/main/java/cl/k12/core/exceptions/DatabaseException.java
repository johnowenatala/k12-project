package cl.k12.core.exceptions;

public class DatabaseException extends K12Exception {

	private static final long serialVersionUID = -3368039055615868230L;

	public DatabaseException() {
		super();
	}

	public DatabaseException(String message, Throwable cause) {
		super(message, cause);
	}

	public DatabaseException(String message) {
		super(message);
	}

	public DatabaseException(Throwable cause) {
		super(cause);
	}

}
