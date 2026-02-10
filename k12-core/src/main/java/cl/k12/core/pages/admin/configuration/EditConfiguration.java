package cl.k12.core.pages.admin.configuration;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.chenillekit.tapestry.core.components.Hidden;

import cl.k12.core.components.InPlaceEditor;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteConfiguration;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ImageAssetSource;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.TypesRegistry;
import cl.k12.core.util.EventReturnConstants;

@Import( library = "EditConfiguration.js")
public class EditConfiguration {
	@Property
	private SiteConfiguration configuration;
	
	@Property
	private Site site;
	
	@Property
	private ResourceType indexResourceType;
	
	@Inject
	private Configuration configurationService;
	
	@Inject
	private TypesRegistry typesRegistry;
	
	@Inject
	private ImageAssetSource imageAssetSource;

	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private Request request;

	@Inject
	private Block indexSelectorBlock;

	@Component
	private Hidden selectedResourceInput;
	
	@Inject
	private Block indexResourceBlock;
	
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private HibernateSessionManager hsm;
	
	@InjectPage
	private ResourceHandlingError errorPage;
	
	Object onActivate() {
		try {
			accessControlManager.check(CoreAction.EDIT_SITE_CONFIGURATION.toAction(), null);
			configuration = configurationService.getSiteConfigurationEntity();
			site = configurationService.getSite();
			if(configuration.getIndexResource() != null) {
				indexResourceType = typesRegistry.getFullResourceType(configuration.getIndexResource().getType());
			}
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}
	
	public String getCompletePath() {
		Resource current = configurationService.getIndexResource();
		String path = current.getName();
		Resource root = configurationService.getRootFolder();
		while (!root.equals(current) && current.getParent() != null && !current.equals(current.getParent())) {
			path = current.getParent().getName() + "/" + path;
			current = current.getParent();
		}
		return path;
	}
	
	
	public Asset getIndexResourceIcon() {
		return imageAssetSource.getImage(indexResourceType.getIconPath(), ImageAssetSource.WellKnownImage.notFound16x16);
	}
	
	@Property
	private long indexResourceIdSelected;
	
	void onPrepareForRenderFromChooseIndexResource() {
		if(configuration.getIndexResource() != null) {
			indexResourceIdSelected = configuration.getIndexResource().getId();
		}
	}
	
	public String getSelectedResourceHiddenId() {
		return selectedResourceInput.getClientId();
	}
	
	Object onSuccessFromChooseIndexResource() {
		try {
			Resource resource = resourceManager.getAnyVersion(indexResourceIdSelected);
			accessControlManager.check(CoreAction.EDIT_SITE_CONFIGURATION_CHANGE_INDEX_RESOURCE.toAction(), resource);
			configuration.setIndexResource(resource);
			hsm.commit();
			indexResourceType = typesRegistry.getFullResourceType(resource.getType());
			return indexResourceBlock;
		} catch (Exception e) {
			if (request.isXHR()) {
				return errorPage.setMessage(e.getLocalizedMessage()).getErrorBlock();
			}
			return errorPage.setMessage(e.getLocalizedMessage());
		}
	}
	
	Block onShowIndexSelector() {
		return indexSelectorBlock;
	}
	
	@SuppressWarnings("unused")
	@Component(parameters = { "value=site.name", "align = left", "size=10", "context=2", "elementId=prop:siteNameEditorId" })
	private InPlaceEditor siteNameEditor;
	
	public String getSiteNameEditorId() {
		return "site_" + site.getId();
	}
	
	
	@OnEvent(component = "siteNameEditor", value = InPlaceEditor.SAVE_EVENT)
	void actionFromResourceNameEditor(long id,String newName) throws DatabaseException, ActionCheckFailureException {
		accessControlManager.check(CoreAction.EDIT_SITE_CONFIGURATION_RENAME_SITE.toAction(),null, newName);
		site.setName(newName);
		hsm.commit();
	}
	
}
