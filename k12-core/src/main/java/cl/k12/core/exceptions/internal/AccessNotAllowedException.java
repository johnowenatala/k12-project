package cl.k12.core.exceptions.internal;

import cl.k12.core.exceptions.CoreException;

public class AccessNotAllowedException extends CoreException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -4626917828632086152L;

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
