package cl.k12.core.components;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ResourceManager;

public class Breadcrumbs {

	@Parameter(allowNull=false,defaultPrefix=BindingConstants.PROP,required=true)
	private Resource resource;
	
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private Configuration config;

	private Collection<Resource> breadCrumbs = null;

	@SuppressWarnings("unused")
	@Property
	private Resource breadCrumb;
	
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

	public long getRootFolderId() {
		return config.getRootFolder().getId();
	}
}
