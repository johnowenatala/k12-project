package cl.k12.core.exceptions;

public class NoSuchAdapterException extends CoreException {

	private static final long serialVersionUID = 3652114232377148003L;

	public NoSuchAdapterException() {
		super();
	}

	public NoSuchAdapterException(String message, Throwable cause) {
		super(message, cause);
	}

	public NoSuchAdapterException(String message) {
		super(message);
	}

	public NoSuchAdapterException(Throwable cause) {
		super(cause);
	}

}
