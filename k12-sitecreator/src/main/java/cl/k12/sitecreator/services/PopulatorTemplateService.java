/**
 * $Id: PopulatorTemplateService.java 2850 2011-03-21 22:36:32Z john $
 */
package cl.k12.sitecreator.services;

import java.util.Map;

import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.model.entities.Resource;
import cl.k12.sitecreator.model.TemplateException;

/**
 * @author john
 *
 */
public interface PopulatorTemplateService {

	public abstract void init(String templateAssetsPath) throws NoSuchAdapterException;

	public abstract String parseTemplate(String templateName, Resource resource) throws TemplateException;

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public abstract String parseTemplate(String templateName, Resource resource, Map optionalParameters) throws TemplateException;

}