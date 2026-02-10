/**
 * $Id: PopulationException.java 2851 2011-03-22 18:35:01Z john $
 */
package cl.k12.sitecreator.model;

import cl.k12.core.exceptions.K12Exception;

/**
 * @author john
 *
 */
public class PopulationException extends K12Exception {

	private static final long serialVersionUID = -423034098599653521L;

	/**
	 * @param message
	 * @param cause
	 */
	public PopulationException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
	 * @param message
	 */
	public PopulationException(String message) {
		super(message);
	}

	/**
	 * @param cause
	 */
	public PopulationException(Throwable cause) {
		super(cause);
	}

}
