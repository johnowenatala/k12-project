package cl.k12.core.pages.resourcepermission;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;

public class AdvancedResourcePermission {

	private Collection<Resource> breadCrumbs = null;
	
	@Property
	private Resource resource = null;
	
	@Inject
	private Configuration config;
	
	@Inject
	private ResourceManager resourceManager;
	
	@SuppressWarnings("unused")
	@Property
	private Resource breadCrumb;
	
	@Inject
	private AccessControlManager manager;
	
	@InjectPage
	private ResourceHandlingError errorPage;
	
	Object onActivate() {
		if (resource == null) {
			return ViewCore.class;
		}
		return EventReturnConstants.BREAK;
	}

	Object onActivate(long resourceId) {
		resource = null;
		try {
			resource = resourceManager.get(resourceId, ResourceVersion.NEXT);
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION.toAction(), resource);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}

	Object onPassivate() {
		if (resource == null) {
			return null;
		}
		return resource.getId();
	}
	
	public long getRootFolderId() {
		return config.getRootFolder().getId();
	}
	
	public Collection<Resource> getBreadCrumbs() {
		if (breadCrumbs != null) {
			return breadCrumbs;
		}
		List<Resource> breadCrumbsCreate = new ArrayList<Resource>();
		try {
			long lastId = resource.getId();
			Resource current = resourceManager.get(resource.getParent());
			while (current.getId() != lastId) {
				breadCrumbsCreate.add(current);
				lastId = current.getId();
				current = resourceManager.get(current.getParent());
			}
			breadCrumbsCreate.remove(breadCrumbsCreate.size() - 1);
			Collections.reverse(breadCrumbsCreate);
			breadCrumbs = breadCrumbsCreate;
			return breadCrumbs;
		} catch (Exception e) {
			breadCrumbs = Collections.emptyList();
			return breadCrumbs;
		}
	}
}
