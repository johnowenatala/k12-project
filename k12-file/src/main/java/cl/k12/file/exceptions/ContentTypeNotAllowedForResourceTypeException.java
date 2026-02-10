package cl.k12.file.exceptions;

import cl.k12.core.exceptions.K12RuntimeException;

public class ContentTypeNotAllowedForResourceTypeException extends
		K12RuntimeException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -2119434121872140603L;

	public ContentTypeNotAllowedForResourceTypeException() {
		super();
	}

	public ContentTypeNotAllowedForResourceTypeException(String message) {
		super(message);
	}

	public ContentTypeNotAllowedForResourceTypeException(Throwable cause) {
		super(cause);
	}

	public ContentTypeNotAllowedForResourceTypeException(String message,
			Throwable cause) {
		super(message, cause);
	}

}
