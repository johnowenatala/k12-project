/**
 * $Id: WrongSiteConfigurationException.java 2755 2011-01-31 13:08:55Z john $
 */
package cl.k12.core.exceptions;

import cl.k12.core.model.entities.SiteConfiguration;

/**
 * @author john
 *
 */
public class WrongSiteConfigurationException extends CoreException {

	private static final long serialVersionUID = 5722954103608115402L;
	
	private SiteConfiguration siteConfiguration;
	
	/**
	 * 
	 */
	public WrongSiteConfigurationException(SiteConfiguration siteConfiguration) {
		this.siteConfiguration = siteConfiguration;
	}

	/**
	 * @param message
	 */
	public WrongSiteConfigurationException(String message, SiteConfiguration siteConfiguration) {
		super(message);
		this.siteConfiguration = siteConfiguration;
	}

	/**
	 * @param cause
	 */
	public WrongSiteConfigurationException(Throwable cause, SiteConfiguration siteConfiguration) {
		super(cause);
		this.siteConfiguration = siteConfiguration;
	}

	/**
	 * @param message
	 * @param cause
	 */
	public WrongSiteConfigurationException(String message, Throwable cause, SiteConfiguration siteConfiguration) {
		super(message, cause);
		this.siteConfiguration = siteConfiguration;
	}
	
	/**
	 * @return the siteConfiguration
	 */
	public SiteConfiguration getSiteConfiguration() {
		return siteConfiguration;
	}

}
