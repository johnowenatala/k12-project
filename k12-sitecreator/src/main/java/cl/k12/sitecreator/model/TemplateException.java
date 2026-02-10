/**
 * $Id: TemplateException.java 2850 2011-03-21 22:36:32Z john $
 */
package cl.k12.sitecreator.model;

import cl.k12.core.exceptions.K12Exception;

/**
 * @author john
 *
 */
public class TemplateException extends K12Exception {

	private static final long serialVersionUID = -8151376362324882005L;

	public TemplateException() {
		super();
	}

	/**
	 * @param message
	 * @param cause
	 */
	public TemplateException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public TemplateException(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public TemplateException(Throwable cause) {
		super(cause);
	}

}
