package cl.k12.core.pages;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Response;
import org.slf4j.Logger;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.NoSuchVersionException;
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
import cl.k12.core.util.EventReturnConstants;

public class DownloadCore {

	@Inject
	private Configuration config;
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private AccessControlManager accessControlManager;
	@Inject
	private Messages messages;

	@Inject
	private Response httpResponse;

	private Resource resource = null;
	
	private ResourceVersion version = ResourceVersion.CURRENT;
	private ResourceExtension extension = null;
	
	@Inject
	private Logger log;
	
	@InjectPage
	private ResourceHandlingError errorPage;
	
	Object onActivate() throws ResourceException {
		if (resource != null) {
			try {
				if (version == ResourceVersion.CURRENT) {					
					accessControlManager.check(CoreAction.VIEW_RESOURCE.toAction(), resource, version);
				} else {
					accessControlManager.check(CoreAction.VIEW_RESOURCE_NON_CURRENT.toAction(), resource, version);
				}
			} catch (ActionCheckFailureException e) {
				return errorPage.setMessage(e.getLocalizedMessage());
			}
			extension = config.getExtension(resource.getType());
			ResponseType responseType;
			try {
				responseType = extension.getResponseType(ResourceExtensionAction.DOWNLOAD, resource);
				if(!responseType.equals(ResponseType.STREAM)) {
					throw new RuntimeException("not-stream-response-on-download");
				}
				return extension.getResponse(ResourceExtensionAction.DOWNLOAD, resource);
			} catch (ResourceException e) {
				throw e;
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
//				log.error("Excepcion inesperada DownloadCore:97", e);
//				return errorPage.setMessage(e.getLocalizedMessage());
			}
		}
		return errorPage;
	}
	
	Object onActivate(long resourceId) throws Exception {
		try {
			resource = resourceManager.get(resourceId,version);
			return EventReturnConstants.CONTINUE;
		} catch (NoSuchVersionException e) {
			if (version != ResourceVersion.NEXT) {
				try {
					version = ResourceVersion.NEXT;
					resource = resourceManager.get(resourceId,version);
				} catch (Exception e1) {
					return errorPage.setMessage(messages.get("no-such-version"));
				} 
			}
		} catch (DatabaseException e) {
			Throwable t = e.getCause();
			if (t != null && t instanceof RuntimeException) {
				throw (RuntimeException)t;
			}
			throw new RuntimeException(e);
		} catch (Exception e) {
			throw e;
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
//			log.error("Excepcion inesperada DownloadCore:153", e);
//			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.CONTINUE;
	}
	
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
}
