/**
 * $Id: BaseURLSourceModified.java 2280 2010-08-19 22:09:35Z raul $
 */
package cl.k12.core.services.impl;

import org.apache.tapestry5.services.BaseURLSource;
import org.apache.tapestry5.services.Request;

/**
 * 
 */
public final class BaseURLSourceModified implements BaseURLSource {

	private Request request;

	/**
	 * @param request
	 */
	public BaseURLSourceModified(Request request) {
		this.request = request;
	}

	public String getBaseURL(boolean secure) {
		// cambiamos el host al host que viene en el request pues pueden ser
		// varios diferentes
		return String.format("%s://%s", secure ? "https" : "http", request.getHeader("Host"));
//		return String.format("%s://%s", secure ? "https" : "http", "llala");
	}

}
