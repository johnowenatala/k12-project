/**
 * $Id: AbstractErrorPage.java 2401 2010-10-13 21:14:50Z john $
 */
package cl.k12.core.pages.error;

import org.apache.tapestry5.annotations.Property;

import cl.k12.core.ipages.ErrorPage;

/**
 * @author john
 *
 */
public class AbstractErrorPage implements ErrorPage {

	@Property(read=true,write=false)
	private String message;
	
	/* (non-Javadoc)
	 * @see cl.k12.core.ipages.ErrorPage#reportException(java.lang.String)
	 */
	@Override
	public void setDetailMessage(String message) {
		this.message = message;
	}
	
}
