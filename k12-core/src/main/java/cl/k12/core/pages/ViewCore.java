package cl.k12.core.pages;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.PageLink;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.Response;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.NoSuchVersionException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.ResourceNotFoundException;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;

public class ViewCore {

	private static String EDITABLE_VIEW_ID = "editableView";
	
	@Inject
	private Configuration config;
	
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private Messages messages;

	@Inject
	private Response httpResponse;
	@Inject
	private UserSessionState sessionState;

	@InjectComponent
	private PageLink modifyResourceButton;
	
	@Property(write=false)
	private Resource resource = null;
	
	@SuppressWarnings("unused")
	@Property
	private String infoMessage;
	
	private ResourceVersion version = ResourceVersion.CURRENT;
	
	private ResourceExtension extension = null;
	
	private Object resourceView = null;
	
	@Property
	private boolean editMode;
	
	@Log
	Object onActivate() throws AccessToResourceNotAllowedException, ResourceNotFoundException {
		if (resource == null) {
			resource = config.getIndexResource();
			if (resource != null) {
				try {
					resource = resourceManager.get(resource.getId());
				} catch (Exception e) {
					throw new ResourceNotFoundException(e);
				}
			}
		}
		if (resource != null) {
			try {
				if (version == ResourceVersion.CURRENT) {					
					accessControlManager.check(CoreAction.VIEW_RESOURCE.toAction(), resource, version);
				} else {
					accessControlManager.check(CoreAction.VIEW_RESOURCE_NON_CURRENT.toAction(), resource, version);
				}
			} catch (ActionCheckFailureException e) {
				throw new AccessToResourceNotAllowedException(e.getMessage(), e);
			}
			extension = config.getExtension(resource.getType());
			ResponseType responseType;
			try {
				responseType = extension.getResponseType(ResourceExtensionAction.VIEW, resource);
				if(ResponseType.STREAM.equals(responseType)) {
					return extension.getResponse(ResourceExtensionAction.VIEW, resource);
				}
				resourceView = extension.getResponse(ResourceExtensionAction.VIEW, resource);
				if(ResponseType.PAGE.equals(responseType)) {
					return resourceView;
				}
				return EventReturnConstants.BREAK;
			} catch (ResourceException e) {
//				Throwable t = e.getCause();
//				try {
//					if (t instanceof FileNotFoundException) {
//						httpResponse.sendError(HttpServletResponse.SC_NOT_FOUND, "El archivo no se ha encontrado.");
//					} else if (t instanceof FileTemporarilyUnavailableException) {
//						httpResponse.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Lo sentimos, pero temporalmente el archivo no está disponible. Intente nuevamente en unos momentos.");
//					}
//					return EventReturnConstants.BREAK;
//				} catch (IOException e1) {
//					e1.printStackTrace();
//				}
//				log.error("Excepcion inesperada ViewCore:109", e);
				throw new RuntimeException(e);
			}
		}
		//resource es null ... mmm...
		throw new ResourceNotFoundException(messages.get("no-root-resource"));
	}
	
	@Log
	Object onActivate(long resourceId) throws ResourceNotFoundException, AccessToResourceNotAllowedException {
		try {
			resource = resourceManager.get(resourceId,version);
			return EventReturnConstants.CONTINUE;
		} catch (RuntimeException e) {
			throw e;
		} catch (NoSuchVersionException e) {
			if (version != ResourceVersion.NEXT) {
				try {
					version = ResourceVersion.NEXT;
					infoMessage = messages.get("non-current");
					resource = resourceManager.get(resourceId,version);
				} catch (Exception e1) {
					//Esto solo ocurre cuando no hay la version solicitada ni la NEXT
					throw new ResourceNotFoundException(messages.get("no-such-version"));
				} 
			}
		} catch (DatabaseException e) {
			Throwable t = e.getCause();
			if (t != null && t instanceof RuntimeException) {
				throw (RuntimeException)t;
			}
			throw new RuntimeException(e);
		} catch (Exception e) {
//			Throwable t = e;
//			while (t instanceof RuntimeException) {
//				if (t.getCause() == null) {
//					break;
//				}
//				t = t.getCause();
//			}
//			try {
//				if (t instanceof FileNotFoundException) {
//					httpResponse.sendError(HttpServletResponse.SC_NOT_FOUND, "El archivo no se ha encontrado.");
//					return EventReturnConstants.BREAK;
//				} else if (t instanceof FileTemporarilyUnavailableException) {
//					httpResponse.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "Lo sentimos, pero temporalmente el archivo no está disponible. Intente nuevamente en unos momentos.");
//					return EventReturnConstants.BREAK;
//				}
//			} catch (IOException e1) {
//				e1.printStackTrace();
//			}
//			log.error("Excepcion inesperada ViewCore:149", e);
//			return errorPage.setMessage(e.getLocalizedMessage());
			throw new RuntimeException(e);
		}
		return EventReturnConstants.CONTINUE;
	}
	
	@Log
	void onActivate(long resourceId, ResourceVersion version) {
		this.version = version;
	}
	
	Object[] onPassivate() {
		if(resource == null) return null;
		if(version != ResourceVersion.CURRENT) {
			return new Object[]{resource.getId(),version};
		} else {
			return new Object[]{resource.getId()};
		}
	}
	
	void setupRender() {
		editMode = sessionState != null && 
					sessionState.isEditMode() &&
					accessControlManager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), resource);
	}
	
	void afterRender() {
		if (editMode) {
			javaScriptSupport.addInitializerCall("hoverZone", new JSONObject("buttonId", modifyResourceButton.getClientId(), "elementId", EDITABLE_VIEW_ID));
		}
	}
	
	void setResource(Resource resource) {
		this.resource = resource;
	}

	public String getTitle() {
		return extension.getTitle(ResourceExtensionAction.VIEW, resource);
	}
	
	public Object getResourceView() {
		return resourceView;
	}
	
	public String getEditableViewId() {
		return EDITABLE_VIEW_ID;
	}
}
