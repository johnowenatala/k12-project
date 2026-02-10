package cl.k12.core.components;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.folder.ResourceTypes;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.TypesRegistry;

@SupportsInformalParameters
@Import( library = "TreeResourceSelector.js")
public class TreeResourceSelector {

	@Parameter(allowNull=true)
	private Long selectedResourceId;
	
	@Parameter(defaultPrefix=BindingConstants.LITERAL)
	@Property
	private String callback;
	
	/**
	 * Nota: este parametro puede ser escrito internamente si es null
	 */
	@Property
	@Parameter
	private List<Resource> resources;
	
	@Parameter(value="false")
	@Property
	private boolean showOnlyFolders;

	@Parameter(value="false")
	private boolean selectableFolders;
	
	@Component
	private TreeResourceItems treeResourceItems;
	
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private ComponentResources componentResources;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private DAOFactory factory;
	
	@Inject
	private Configuration config;
	
	@Inject
	private TypesRegistry typesRegistry;
	
	private List<Resource> ancestors;
	
	@Property
	private String containerId;
	
	@Property
	private Long reallySelectedResourceId;
	
	private List<ResourceType> resourcesFilter = null;
	
	private void generateResourcesFilter() {
		resourcesFilter = null;
		if(showOnlyFolders) {
			resourcesFilter = new ArrayList<ResourceType>();
			resourcesFilter.add(typesRegistry.getFullResourceType(ResourceTypes.folderType));
		}		
	}
	
	void setupRender(MarkupWriter writer) {
		treeResourceItems.startFresh();
		generateResourcesFilter();
		reallySelectedResourceId = selectedResourceId;
		containerId = javaScriptSupport.allocateClientId("treeResourceSelectorContainer");
		componentResources.renderInformalParameters(writer);
		ancestors = Collections.emptyList();
		if(resources == null) {
			resources = getInitialResources();
		}
		try {
			if(reallySelectedResourceId != null) {
				ancestors = factory.getResourceIndexDAO().listAncestors(reallySelectedResourceId);
				if(!ancestors.contains(config.getRootFolder())) {
					ancestors.clear();
					reallySelectedResourceId = null;
				}
			}
		} catch (DatabaseException e) {
		}
	}
	
	void afterRender(MarkupWriter writer) {
		javaScriptSupport.addScript("new K12.TreeResourceSelector('%s','%s','%s',%s,%s,%s);",
				containerId,
				componentResources.createEventLink("getFolder","_CONTEXTRESOURCE_", "_CONTEXTSELECTED_"),
				componentResources.createEventLink("getFolder","_CONTEXTRESOURCE_"),
				reallySelectedResourceId,
				callback,
				selectableFolders);
	}
	
	Object onGetFolder(Long folderId) {
		generateResourcesFilter();
		resources = resourceManager.listResources(folderId, resourcesFilter, false);
		return treeResourceItems;
	}

	Object onGetFolder(Long folderId, Long selectedResourceId) {
		generateResourcesFilter();
		reallySelectedResourceId = selectedResourceId;
		resources = resourceManager.listResources(folderId, resourcesFilter, false);
		return treeResourceItems;
	}
	
	//TODO: esto debe encontrar todos los recursos, incluso los q sean necesarios para mostrar inicialmente algun subresource seleccionado
	private List<Resource> getInitialResources() {
		List<Resource> res = resourceManager.listResources(null, resourcesFilter, false);
		return res;
	}
	
}
