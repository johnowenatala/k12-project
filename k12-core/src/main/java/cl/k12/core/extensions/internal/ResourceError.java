/**
 * 
 */
package cl.k12.core.extensions.internal;

import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.internal.services.RequestPageCache;
import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;

import cl.k12.core.extensions.AbstractUnversionedResourceExtension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;

/**
 * @author raul
 *
 */
public class ResourceError extends AbstractUnversionedResourceExtension implements ResourceExtension {
	private static final String PAGE_NAME = "error/ResourceHandling";
	public static final String name = "extentionNotFound";
	public static final short version = 1;
	
	private RequestPageCache requestPageCache;
	
	public ResourceError(RequestPageCache requestPageCache,
			LocalizedMessages localizedMessages, 
			ServiceResources serviceResources,
			ComponentSource componentSource,
			ComponentClassResolver resolver,
			DAOFactory factory) {
		super(localizedMessages,serviceResources,componentSource, resolver,factory);
		this.requestPageCache = requestPageCache;
	}

	public void delete(Resource resource) { }

	public Object getResponse(ResourceExtensionAction action, Resource resource) {
		return requestPageCache.get(PAGE_NAME);
	}

	public ResponseType getResponseType(ResourceExtensionAction action,	Resource resource) {
		return ResponseType.PAGE;
	}

	public String name() {
		return name;
	}
	
	public short version() {
		return version;
	}
	
	public ExtensionHeader getHeader() {
		return null;
	}

	public List<ResourceType> types() {
		return Collections.emptyList();
	}

	protected Class<? extends Resource> getClass(ResourceType type) {
		return null;
	}

	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(Class<T> clazz) {
		return null;
	}

	
}
