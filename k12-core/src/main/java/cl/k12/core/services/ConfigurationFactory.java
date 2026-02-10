/**
 * 
 */
package cl.k12.core.services;

import cl.k12.core.exceptions.WrongSiteConfigurationException;
import cl.k12.core.model.entities.Site;


/**
 * @author raul
 *
 */
public interface ConfigurationFactory {

	public Configuration getConfiguration(String hostName) throws WrongSiteConfigurationException;
	
//	public boolean hasConfigurationFor(String hostName);
	public Site getSiteFor(String hostName);
}