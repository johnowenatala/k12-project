package cl.k12.core.pages;

import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.RequestId;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;

public class EditCore {
	
	@Inject
	private Configuration config;
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private Messages messages;

	@Property
	private Resource resource = null;
	
	private Object resourceEdit = null;

	private enum ActionButton {PREVIEW, SAVE, PUBLISH }
	
	private ActionButton activeButton = ActionButton.SAVE;
	
	@SuppressWarnings("unused")
	@Property
	private String dontPublishReason;
	
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String infoMessage;
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String warningMessage;
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String errorMessage;
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String successMessage;
	
	private Object resourcePreview = null;

	@Inject
	private RequestId rId;
	
	Object onActivate() throws AccessToResourceNotAllowedException {
		try {
			if (resource != null) {
				try {
					accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), resource,rId.getId());
					if (infoMessage == null && warningMessage == null && errorMessage == null && successMessage == null) {
						if (!accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), resource)) {
							infoMessage = messages.format("moderate-message",resource.getName());
						}
					}
				} catch (ActionCheckFailureException e) {
					throw new AccessToResourceNotAllowedException(e.getMessage(), e);
				}
				
				ResourceExtension extension = config.getExtension(resource.getType());
//				try {
				ResponseType responseType = extension.getResponseType(ResourceExtensionAction.EDIT, resource);
				resourceEdit = extension.getResponse(ResourceExtensionAction.EDIT, resource);
				if(ResponseType.PAGE.equals(responseType)) {
					return resourceEdit;
				}
				return EventReturnConstants.BREAK;
//				} catch (ResourceException e) {
//					throw e;
//				}
			}
		} catch (RuntimeException e) {
			throw e;
		} catch (AccessToResourceNotAllowedException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return ViewCore.class;
	}
	
	Object onActivate(long resourceId) {
		try {
			resource = resourceManager.get(resourceId,ResourceVersion.NEXT);
//			if (resource == null) {
//				err("NULL-RESOURCE : "+resourceId);
//			}
			return EventReturnConstants.CONTINUE;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	
	Long onPassivate() {
		if(resource == null) return null;
		return resource.getId();
	}
	
	public String getResourceName() {
		return resource == null ? "null" : resource.getName();
	}
	
	public Object getResourceEdit() {	
		return resourceEdit;
	}
	
	boolean onSelectedFromPreview() {
		activeButton = ActionButton.PREVIEW;
		return true;
	}
	
	boolean onSelectedFromSave() {
		activeButton = ActionButton.SAVE;
		return true;
	}
	
	boolean onSelectedFromPublish() {
		activeButton = ActionButton.PUBLISH;
		return true;
	}
	
	void onActionFromRestore(long resourceId) {
		onActivate(resourceId);
		try {
			resourceManager.replaceEditVersionWith(resource, ResourceVersion.CURRENT);
			successMessage = "Se ha eliminado el borrador, volviendo a la última versión publicada.";
		} catch (Exception e) {
			errorMessage = "No se pudo borrar el borrador.";
		}
	}
	
	void onSuccessFromEditorForm() {
		try {
			
			switch (activeButton) {
				case SAVE:
					resourceManager.save(resource);
					successMessage = messages.format("save-success",resource.getName());
					break;
				case PUBLISH:
					resourceManager.save(resource);
					try {
						accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), resource,rId.getId());
						resourceManager.publish(resource);
						successMessage = messages.format("publish-success",resource.getName());
					} catch (ActionCheckFailureException e) {
//						resourceManager.changeModerationState(resource, new ModerationInfoOld(resource,ModerationState.REQUIRED,null));
//						if (userManager.isModerated(userManager.getCurrentUser())) {
//							infoMessage = messages.format("publish-fail-moderate",resource.getName())
//							 + messages.format("moderate-request-success",resource.getName());
						errorMessage = e.getLocalizedMessage()
							+ messages.format("moderate-request-success",resource.getName());
					}
					break;
				case PREVIEW:
					warningMessage = "Vista previa: Esta es solo una vista preliminar, no implica que se haya guardado este material.";
					break;
			}
		} catch (UnhandleableException e) {
			errorMessage = e.getLocalizedMessage();
		} catch (DatabaseException e) {
			errorMessage = e.getLocalizedMessage();
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	
	public boolean getHasPreview() {
		if (resource == null) {
			return false;
		}
		ResourceExtension extension = config.getExtension(resource.getType());
		ResponseType responseType;
		try {
			responseType = extension.getResponseType(ResourceExtensionAction.VIEW, resource);
		} catch (ResourceException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return false;
		}
		return responseType.equals(ResponseType.COMPONENT);
	}
	
	public boolean getHasVersioning() {
		if (resource == null) {
			return false;
		}
		return resource.isVersioned();
	}
	
	public Object getResourcePreview() {
//		if (resourcePreview == null && otherResource != null) {
//			 
//			ResourceExtension extension = config.getExtension(otherResource.getType());
//			ResponseType responseType;
//			try {
//				responseType = extension.getResponseType(ResourceExtensionAction.VIEW, otherResource);
//				if(responseType.equals(ResponseType.COMPONENT)) {
//					resourcePreview = extension.getResponse(ResourceExtensionAction.VIEW, otherResource);
//				}
//			} catch (ResourceException e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//				return null;
//			}
//		}
		return resourcePreview;
	}
	
	public boolean getCanPublish() {
		return accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), resource);
	}
}
