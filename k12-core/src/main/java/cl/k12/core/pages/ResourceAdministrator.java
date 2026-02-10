package cl.k12.core.pages;

import java.text.Format;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Stack;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.components.InPlaceEditor;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.folder.ResourceTypes;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.pages.resourcepermission.EditResourcePermission;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ImageAssetSource;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.TypesRegistry;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.core.util.FormatUtils;

//TODO: O bien cargar los scripts q se cargan en el primer inplaceeditor line (chenillekit y tooltip) o bien crear elemento brujo (un "..") o bien hacer q sea el mismo inplaceeditor el q se activa a si mismo en modo edicion lugo de crearse.
@Import( library = { "${tapestry.scriptaculous}/controls.js","../js/ResourceAdministrator.js", "../js/RolloverMenu.js", "../components/InPlaceEditor.js" } )
public final class ResourceAdministrator {

	@Inject
	private Configuration config;
	
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private ImageAssetSource imageAssetSource;
	
	@Inject
	private SiteLoader siteLoader;
	
	@Inject
	private TypesRegistry typesRegistry;
	
	@Inject
	private ComponentResources resources;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private Messages messages;

	@Inject
	private Request request;

	@Property
	private Folder folder = null;

	@Property
	private Resource resource;

	private Collection<Resource> breadCrumbs = null;

	@Component
	private Zone updateableContent;
	
	@Inject
	private Block updateableContentBlock;

	@Persist
	private Long lastAjaxFolderId;

	@Persist
	@Property
	private Stack<Long> previousFolderIds;
	
	@Persist
	private Long previousFolderId;

	@Property
	private ResourceType currentNewType;

	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	
	/**
	 * Inicializa la variable persistente
	 */
	private void initializePreviousFolders() {
		if(previousFolderIds == null) {
			previousFolderIds = new Stack<Long>();
		}
	}

	void afterRender() {
//		javaScriptSupport.addScript("$(ResourceAdministrator.contentZoneId).observe(ResourceAdministrator.changeSelectedResourcesEvent, ResourceAdministrator.handleSelectedResourcesChanged);");
		javaScriptSupport.addScript("ResourceAdministrator.getFolderURL = \"%s\";", getGetFolderURL());
		javaScriptSupport.addScript("ResourceAdministrator.upFolderId = \"%s\";", folder.getParent().getId());
		javaScriptSupport.addScript("ResourceAdministrator.homeFolderId = \"%s\";", getRootFolderId());
		javaScriptSupport.addScript("ResourceAdministrator.currentFolderId = \"%s\";", folder.getId());
		javaScriptSupport.addScript("ResourceAdministrator.goToResourceURL = \"%s\";", getGoToResourceURL());
		javaScriptSupport.addScript("ResourceAdministrator.goBackFolderURL = \"%s\";", getGoBackFolderURL());
		javaScriptSupport.addScript("ResourceAdministrator.createNewURL = \"%s\";", getCreateNewURL());
		javaScriptSupport.addScript("ResourceAdministrator.deleteURL = \"%s\";", getDeleteURL());
		javaScriptSupport.addScript("ResourceAdministrator.copyURL = \"%s\";", getCopyURL());
		javaScriptSupport.addScript("ResourceAdministrator.moveURL = \"%s\";", getMoveURL());
		javaScriptSupport.addScript("ResourceAdministrator.goToEditResourceURL = \"%s\";", getGoToEditResourceURL());
		javaScriptSupport.addScript("ResourceAdministrator.goToEditPermissionsURL = \"%s\";", getGoToPermissionsResourceURL());
		javaScriptSupport.addScript("ResourceAdministrator.resourceTargetChoserURL = \"%s\";", getResourceTargetChoserURL());
		javaScriptSupport.addScript("ResourceAdministrator.nameEditorIdPrefix = \"%s\";", nameEditorIdPrefix);
//		javaScriptSupport.addScript("ResourceAdministrator.resetSelectedResources();");
		javaScriptSupport.addScript("ResourceAdministrator.newResourceButton = new RolloverMenu($('%s'),$('%s'));", getCreateNewButtonClientId(),getCreateNewDialogClientId());
		javaScriptSupport.addScript("ResourceAdministrator.newResourceButton.%s();", (isCantCreateResource() ? "disable" : "enable"));
		// support.addScript(
		// "$(\"createNewDialog\").observe('mouseout', function() {alert('h');});"
		// );
	}
	void onAddContentJavascript() {
		javaScriptSupport.addScript("$(ResourceAdministrator.contentZoneId).observe(ResourceAdministrator.changeSelectedResourcesEvent, ResourceAdministrator.handleSelectedResourcesChanged);");
		javaScriptSupport.addScript("ResourceAdministrator.resetSelectedResources();");
	}
	@Persist private boolean onActivate2;
	void onProgressiveDisplay() {
		if (onActivate2) {
			if (previousFolderId != null) {
				onActivate(previousFolderId);
			}
			onActivate2 = false;
		} else {
			if (lastAjaxFolderId != null) {
				onActivate(lastAjaxFolderId);
			}
		}
	}

	Object onActivate() {
		initializePreviousFolders();
		if (lastAjaxFolderId != null && !request.isXHR()) {
			onActivate(lastAjaxFolderId);
		}
		if (folder == null) {
			folder = config.getRootFolder();
//			folder.setName(config.getSite().getName());
		}
		try {
			accessControlManager.check(CoreAction.LIST_FOLDER.toAction(), folder);
		} catch (ActionCheckFailureException e) {
			if (request.isXHR()) {
				return errorPage.setMessage(e.getLocalizedMessage()).getErrorBlock();
			}
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.CONTINUE;
	}

	Object onActivate(long resourceId) {
		onActivate2 = true;
		initializePreviousFolders();
		if (previousFolderId != null) {
			if (previousFolderIds.size() > 20) {
				previousFolderIds.removeElement(0);
			}
			previousFolderIds.push(previousFolderId);
		}
		try {
			folder = (Folder) resourceManager.get(resourceId);
			accessControlManager.check(CoreAction.LIST_FOLDER.toAction(), folder);			
			previousFolderId = resourceId;
			return EventReturnConstants.BREAK;
		} catch (Exception e) {
			folder = null;
			if (previousFolderIds.size() > 0 && previousFolderIds.peek() == previousFolderId) {
				previousFolderIds.pop();
			}
			if (request.isXHR()) {
				return errorPage.setMessage(e.getLocalizedMessage()).getErrorBlock();
			}
			return errorPage.setMessage(e.getLocalizedMessage());
		}
	}

	Object onGetBackFolder() {
		previousFolderId = null;
		if (previousFolderIds.empty()) {
			Object activateReturn = onActivate();
			if (activateReturn == EventReturnConstants.CONTINUE) {				
				return updateableContent;
			}
			return activateReturn;
		}
		Long previousId = previousFolderIds.pop();
		return onGetFolder(previousId);
	}

	Object onGetFolder(long folderId) {
		Object result = onActivate(folderId);
		if (result != EventReturnConstants.BREAK) {
			return result;
		}
		if (request.isXHR()) {
			lastAjaxFolderId = folderId;
		}
		return updateableContentBlock;
	}

	Object onCreateNew(int resourceTypeId, long parentFolderId) {
		Folder parentFolder = null;
		JSONObject jo = new JSONObject();
		boolean success = true;
		String messageDetail = "";
		try {
			parentFolder = (Folder) resourceManager.get(parentFolderId);
			accessControlManager.check(CoreAction.CREATE_RESOURCE.toAction(), parentFolder);
			Resource newResource = resourceManager.createNew(typesRegistry.getFullResourceType(resourceTypeId),	parentFolder);
			JSONObject params = new JSONObject();
			params.put("resourceId", newResource.getId());
			jo.put("callbackParameters", params);
		} catch (Exception e) {
			success = false;
			messageDetail = " " + e.getLocalizedMessage();
		}
		jo.put("success", success);
		jo.put("message", success ? messages.get("newResourceCreated") : (messages.get("newResourceError") + messageDetail ) );
		return jo;
	}

	Object onDelete(Object... resourceIds) {
		JSONObject jo = new JSONObject();
		boolean success = true;
		String messageDetail = "";
		for (Object resourceId : resourceIds) {
			try {
				long parsedResourceId = Long.parseLong(resourceId.toString());
				Resource resource = resourceManager.getAnyVersion(parsedResourceId);
				accessControlManager.check(CoreAction.DELETE_RESOURCE.toAction(), resource);
				resourceManager.delete(resource);
			}  catch (Exception e) {
				success = false;
				if (!"".equals(messageDetail)) {					
					messageDetail += " " + e.getLocalizedMessage();
				} else {
					messageDetail += ", " + e.getLocalizedMessage();					
				}
			}
		}
		jo.put("success", success);
		jo.put("message", success ? messages.get("resourcesDeleted") : (messages.get("resourcesDeletedError") + messageDetail ) );
		return jo;
	}
	
	Object onMove(Object... params) {
		JSONObject jo = new JSONObject();
		boolean success = true;
		String messageDetail = "";
		if(params.length < 2) {
			success = false;
		} else {
			try {
				long destinationId = Long.parseLong(params[0].toString());
				Folder destination = (Folder)resourceManager.get(destinationId);
				Object[] resourceIds = new Object[params.length-1];
				System.arraycopy(params, 1, resourceIds, 0, resourceIds.length);
				for (Object resourceId : resourceIds) {
					try {
						long parsedResourceId = Long.parseLong(resourceId.toString());
						Resource resource = resourceManager.getAnyVersion(parsedResourceId);
						accessControlManager.check(CoreAction.MOVE_RESOURCE.toAction(), resource, destination);
						resourceManager.moveTo(resource,destination);
					} catch (Exception e) {
						success = false;
						if (!"".equals(messageDetail)) {					
							messageDetail += " " + e.getLocalizedMessage();
						} else {
							messageDetail += ", " + e.getLocalizedMessage();					
						}
					}
				}
			}  catch (Exception e) {
				success = false;
				if (!"".equals(messageDetail)) {					
					messageDetail += " " + e.getLocalizedMessage();
				} else {
					messageDetail += ", " + e.getLocalizedMessage();					
				}
			}
		}
		jo.put("success", success);
		jo.put("message", success ? messages.get("resourcesMoved") : (messages.get("resourcesMovedError") + messageDetail ) );
		
		return jo;
	}
	
	Object onCopy(Object... params) {
		JSONObject jo = new JSONObject();
		boolean success = true;
		String messageDetail = "";
		if(params.length < 2) {
			success = false;
		} else {
			try {
				long destinationId = Long.parseLong(params[0].toString());
				Folder destination = (Folder)resourceManager.get(destinationId);
				Object[] resourceIds = new Object[params.length-1];
				System.arraycopy(params, 1, resourceIds, 0, resourceIds.length);
				for (Object resourceId : resourceIds) {
					try {
						long parsedResourceId = Long.parseLong(resourceId.toString());
						Resource resource = resourceManager.getAnyVersion(parsedResourceId);
						accessControlManager.check(CoreAction.COPY_RESOURCE.toAction(), resource, destination);
						resourceManager.copy(resource,destination);
					} catch (Exception e) {
						success = false;
						if (!"".equals(messageDetail)) {					
							messageDetail += " " + e.getLocalizedMessage();
						} else {
							messageDetail += ", " + e.getLocalizedMessage();					
						}
					}
				}
			}  catch (Exception e) {
				success = false;
				if (!"".equals(messageDetail)) {					
					messageDetail += " " + e.getLocalizedMessage();
				} else {
					messageDetail += ", " + e.getLocalizedMessage();					
				}
			}
		}
		jo.put("success", success);
		jo.put("message", success ? messages.get("resourcesCopied") : (messages.get("resourcesCopiedError") + messageDetail ) );
		
		return jo;
	}

	@OnEvent(component = "resourceNameEditor", value = InPlaceEditor.SAVE_EVENT)
	void actionFromResourceNameEditor(long id, String newName) throws DatabaseException, ActionCheckFailureException {
		accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), resource);
		resourceManager.rename(resourceManager.getAnyVersion(id), newName);
	}

//	private void executeActionFromResourceNameEditor(long id, String newName) throws DatabaseException {
//		resourceManager.rename(resourceManager.getAnyVersion(id), newName);
//	}

	public Asset getDefaultImage() {
		return imageAssetSource.getImage(ImageAssetSource.WellKnownImage.notFound16x16.getFileName());
	}

	public Format getDateFormat() {
		return FormatUtils.getDateTimeFormat();
	}

	public Collection<Resource> getBreadCrumbs() {
		if (breadCrumbs != null) {
			return breadCrumbs;
		}
		if (folder == null) {
			breadCrumbs = Collections.emptyList();
			return breadCrumbs;
		}
		List<Resource> breadCrumbsCreate = new ArrayList<Resource>();
		try {
			Resource current = folder;
			long lastId;
			do {
				breadCrumbsCreate.add(current);
				lastId = current.getId();
				current = resourceManager.get(current.getParent());
			} while (current.getId() != lastId);
			breadCrumbsCreate.remove(breadCrumbsCreate.size() - 1);
			Collections.reverse(breadCrumbsCreate);
			breadCrumbs = breadCrumbsCreate;
			return breadCrumbs;
		} catch (Exception e) {
			breadCrumbs = Collections.emptyList();
			return breadCrumbs;
		}
	}

	public Collection<Resource> getChildren() {
		if (folder == null || folder.children().isEmpty()) {
			return Collections.emptyList();
		}
		List<Resource> result = new ArrayList<Resource>(folder.children().size());
		try {
			for (Resource resource : folder.children()) {
				if (!folder.equals(resource)) {
					resource = resourceManager.getAnyVersion(resource.getId());
					if (resource instanceof Folder) {
						if (accessControlManager.hasAccess(CoreAction.LIST_FOLDER.toAction(), resource)) {							
							result.add(resource);
						}
					} else {
						if (accessControlManager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), resource)) {							
							result.add(resource);
						}					
					}
				}
			}
		} catch (Exception e) {
			return Collections.emptyList();
		}
		return result;
	}

	public List<ResourceType> getAllResourceTypes() {
		Map<ResourceType, Boolean> resourceTypes = siteLoader.getThisSite().getResourceTypes();
		List<ResourceType> validResourceTypes = new ArrayList<ResourceType>();
		for (ResourceType r : resourceTypes.keySet()) {
			if (resourceTypes.get(r)) {
				validResourceTypes.add(typesRegistry.getFullResourceType(r));
			}
		}
		return validResourceTypes;
	}

	public Asset getCurrentNewTypeImage() {
		return imageAssetSource.getImage(currentNewType.getIconPath(), ImageAssetSource.WellKnownImage.notFound16x16);
	}

	public Asset getResourceTypeIcon() {
		return imageAssetSource.getImage(resource.getType().getIconPath(),
				ImageAssetSource.WellKnownImage.notFound16x16);
	}
	
	public Asset getFolderTypeIcon() {
		return imageAssetSource.getImage(folder.getParent().getType().getIconPath(),
				ImageAssetSource.WellKnownImage.notFound16x16);
	}

	public String getResourceLink() {
		if (ResourceTypes.folderType.equals(resource.getType())) {
			return null;
		}
		return "icore/viewcore";
	}

	public String getOpenResourceAction() {
		if (getResourceLink() != null) {
			return String.format("ResourceAdministrator.makeAction(\"toResource\",%s);return false;", resource.getId());
		} else {
			return String.format("ResourceAdministrator.getFolder(%s); return false;", resource.getId());
		}
	}

	public boolean getContentVisible() {
		// if(!request.isXHR()) return false;
		return true;
	}

	public long getRootFolderId() {
		return config.getRootFolder().getId();
	}
	
	public boolean isRootFolder(Folder folder) {
		if(folder == null) {
			return false;
		}
		return config.getRootFolder().getId() == folder.getId();
	}

	public String getGetFolderURL() {
		return resources.createEventLink("getFolder").toURI();
	}

	public String getGoToResourceURL() {
		return pageRenderLinkSource.createPageRenderLink(ViewCore.class).toURI();
	}

	public String getGoToEditResourceURL() {
		return pageRenderLinkSource.createPageRenderLink(EditCore.class).toURI();
	}
	public String getGoToPermissionsResourceURL() {
		return pageRenderLinkSource.createPageRenderLink(EditResourcePermission.class).toURI();
	}

	public String getGoBackFolderURL() {
		return resources.createEventLink("getBackFolder").toURI();
	}

	public String getCreateNewButtonClientId() {
		return "newResourceButton";
	}

	public String getCreateNewDialogClientId() {
		return "createNewDialog";
	}

	public String getCreateNewURL() {
		return resources.createEventLink("createNew").toURI();
	}

	public String getDeleteURL() {
		return resources.createEventLink("delete").toURI();
	}
	
	public String getCopyURL() {
		return resources.createEventLink("copy").toURI();
	}
	
	public String getMoveURL() {
		return resources.createEventLink("move").toURI();
	}
	
	public String getResourceTargetChoserURL() {
		return resources.createEventLink("targetChooser").toURI();
	}
	
	@Inject
	private Block targetChooserDialog;
	
	Block onTargetChooser() {
		return targetChooserDialog;
	}
	
	public boolean isCantCreateResource(){
		return !accessControlManager.hasAccess(CoreAction.CREATE_RESOURCE.toAction(), folder);
	}
	
	public boolean isCanEditResource(){
		return accessControlManager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), resource);
	}
	
	public String getEditableClass(){
		return (isCanEditResource()?"editable":"");
	}
	
	@Property
	private String nameEditorIdPrefix = "r_";
	
	public String getNameEditorId() {
		return nameEditorIdPrefix + resource.getId();
	}
	
	@SuppressWarnings("unused")
	@Property
	private String backFolderString;
}
