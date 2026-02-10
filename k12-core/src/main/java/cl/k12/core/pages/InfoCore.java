package cl.k12.core.pages;

import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;

public class InfoCore {

	@Inject
	private Configuration config;
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private AccessControlManager accessControlManager;

	private Resource resource = null;
	private ResourceExtension extension = null;
	private Object resourceInfo = null;
	
	@InjectPage
	private ResourceHandlingError errorPage;
	
	Object onActivate() {
		if (resource == null) {
			resource = config.getIndexResource();
			if (resource != null) {
				try {
					resource = resourceManager.get(resource.getId());
				} catch (Exception e) {
					return errorPage.setMessage(e.getLocalizedMessage());
				}
			}
		}
		if (resource != null) {
			try {				
				accessControlManager.check(CoreAction.INFO_RESOURCE.toAction(), resource);
			} catch (ActionCheckFailureException e) {
				return errorPage.setMessage(e.getLocalizedMessage());
			}
			extension = config.getExtension(resource.getType());
			ResponseType responseType;
			try {
				responseType = extension.getResponseType(ResourceExtensionAction.INFO, resource);
				if(responseType.equals(ResponseType.STREAM)) {
					return extension.getResponse(ResourceExtensionAction.INFO, resource);
				}
				resourceInfo = extension.getResponse(ResourceExtensionAction.INFO, resource);
				return EventReturnConstants.CONTINUE;
			} catch (ResourceException e) {
				return errorPage.setMessage(e.getLocalizedMessage());
			}
		}
		return errorPage;
	}
	
	Object onActivate(long resourceId) {
		try {
			resource = resourceManager.get(resourceId);
			return EventReturnConstants.CONTINUE;
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
	}
	
	long onPassivate() {
		return resource.getId();
	}
	
	public String getTitle() {
		return extension.getTitle(ResourceExtensionAction.INFO, resource);
	}
	
	public Object getResourceInfo() {
		return resourceInfo;
	}
	
	
	
}
