package cl.k12.core.pages.moderation;

import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.ModerationManager.ModerableType;
import cl.k12.core.util.EventReturnConstants;

public class ViewModeration {

	@Property
	private Resource resource;
	
	@Inject
	private Configuration config;

	@Inject
	private ResourceManager resourceManager;

	@Inject
	private AccessControlManager accessControlManager;
	
	@InjectPage
	private ResourceHandlingError errorPage;
		
	Object onActivate() {
		return errorPage.setMessage("Aun no es soportado este tipo de moderacion");
	}
	Object onActivate(Object object) {
		return errorPage.setMessage("Aun no es soportado este tipo de moderacion");
	}
	Object onActivate(ModerableType type, long id) {
		try {
			if (type != ModerableType.RESOURCE) {
				return errorPage.setMessage("Aun no es soportado este tipo de moderacion");
			}
			resource = resourceManager.get(id,ResourceVersion.NEXT);
			accessControlManager.check(CoreAction.MODERATE_RESOURCE.toAction(), resource);
			return EventReturnConstants.BREAK;
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
	}
	
	Object[] onPassivate() {
		return new Object[]{ModerableType.RESOURCE.name(),resource.getId()};
	}
	
	private Object resourcePreview;
	
	public Object getResourcePreview() {
		if (resourcePreview == null) {
			 
			ResourceExtension extension = config.getExtension(resource.getType());
			ResponseType responseType;
			try {
				responseType = extension.getResponseType(ResourceExtensionAction.VIEW, resource);
				if(responseType.equals(ResponseType.COMPONENT)) {
					resourcePreview = extension.getResponse(ResourceExtensionAction.VIEW, resource);
				} else {
					resourcePreview = extension.getResponse(ResourceExtensionAction.INFO, resource);
				}
			} catch (ResourceException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				return null;
			}
		}
		return resourcePreview;
	}
	public String getNext() {
		return "NEXT";
	}
}
