package cl.k12.core.components;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.Iterator;
import java.util.List;
import java.util.Stack;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.internal.util.CollectionFactory;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.folder.ResourceTypes;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ImageAssetSource;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.TypesRegistry;

public class TreeResourceItems {

	@Parameter(allowNull=true)
	@Property
	private Long selectedResourceId;
	
	@Property
	@Parameter
	private List<Resource> resources;
	
	@Parameter(value="false")
	private boolean showOnlyFolders;

	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private ImageAssetSource imageAssetSource;
	
	@Inject
	private TypesRegistry typesRegistry;
	
	@Inject
	private Configuration config;
	
	@Inject
	private DAOFactory factory;
	
	@Property
	private Resource currentResource;
	
	private Iterator<Resource> currentIterator;
	
	private List<Resource> ancestors = new ArrayList<Resource>();
	
	private Stack<Iterator<Resource>> stack = new Stack<Iterator<Resource>>();
	
	private List<ResourceType> resourcesFilter = null;
	
	private boolean startFresh = false;
	
	public void startFresh() {
		startFresh = true;
	}
	
	@Inject
	private AccessControlManager accessControlManager;
	
	private void filterAccessOnResources(List<Resource> resources) {
		for(int i = 0; i < resources.size(); i++) {
			if(!accessControlManager.hasAccess(CoreAction.VIEW_RESOURCE_ON_TREE_SELECTOR.toAction(), resources.get(i))) {
				resources.remove(i);
				i--;
			}
		}
	}
	
	void setupRender(MarkupWriter writer) {
		if(showOnlyFolders) {
			resourcesFilter = new ArrayList<ResourceType>();
			resourcesFilter.add(typesRegistry.getFullResourceType(ResourceTypes.folderType));
		}
		//TODO: mejor usar isBound()
		if(resources == null) {
			resources = getInitialResources();
		}
		// filtramos los recursos que no podemos ver
		filterAccessOnResources(resources);
		stack.push(resources.iterator());
		
		//si estamos imprimiento el primer nivel de recursos (o sea, los que están dentro de ROOT)
		if(startFresh) {
			List<Resource> root = CollectionFactory.newList();
			root.add(config.getRootFolder());
			currentIterator = root.iterator();
		} else {
			currentIterator = stack.pop();			
		}
		try {
			if(selectedResourceId != null) {
				ancestors = factory.getResourceIndexDAO().listAncestors(selectedResourceId);
			}
		} catch (DatabaseException e) {
		}
	}
	
	boolean beginRender(MarkupWriter writer) {
		if(skipBeginRender) {
			skipBeginRender = false;
		} else {			
			writer.element("div", "class", "treeGridChilds");
		}
		if(currentIterator.hasNext()) {
			currentResource = currentIterator.next();
			return true;
		} else {
			return false;
		}
	}
	
	boolean beforeRenderTemplate(MarkupWriter writer) {
		int hola = 4; hola++;
		if(isResourceAFolder()) {
			writer.element("div", "class", "treeGridParent");
		}
		return true;
	}
	
	boolean afterRenderTemplate(MarkupWriter writer) {
		if(isResourceAFolder()) {
			if(ancestors.contains(currentResource) || config.getRootFolder().equals(currentResource)) {
				if(!config.getRootFolder().equals(currentResource)) {
					stack.push(currentIterator);
					List<Resource> resources = resourceManager.listResources((Folder)currentResource, resourcesFilter, false);
					// filtramos los que no se pueden ver
					filterAccessOnResources(resources);
					currentIterator = resources.iterator();
				} else {
					//si estamos imprimiendo el recurso raiz, tenemos que dejar ese iterador al ppio
					//para q dp haga que se cierre el elemento del root
					stack.add(0,currentIterator);
					currentIterator = stack.pop();
				}
				skipAfterRender = true;
				innerLevels++;
				return true;
			} else {
				writer.end();
			}
		}
		if(currentIterator.hasNext()) {
			currentResource = currentIterator.next();
			return false;
		}
		return true;
	}
	
	private int innerLevels = 0;
	private boolean skipAfterRender = false;
	private boolean skipBeginRender = false;
	
	boolean afterRender(MarkupWriter writer) {
		if(skipAfterRender) {
			skipAfterRender = false;
			return false;
		}
		if(innerLevels > 0) {
			writer.end();
			skipBeginRender = true;
			innerLevels--;
		}
		writer.end();
		try {
			currentIterator = stack.pop();
		} catch (EmptyStackException e) {
			return true;
		}
		return false;
	}
	
	public boolean isCurrentResourceInSelectedPath() {
		if(ancestors != null && ancestors.contains(currentResource)) {
			return true;
		}
		return false;
	}
	
	public List<Resource> getCurrentResourceChilds() {
		return resourceManager.listResources(currentResource.getId(), null, false);
	}
	
	//TODO: esto debe encontrar todos los recursos, incluso los q sean necesarios para mostrar inicialmente algun subresource seleccionado
	private List<Resource> getInitialResources() {
		return resourceManager.listResources(null, resourcesFilter, false);	
	}
	
	public Asset getResourceTypeIcon() {
		return imageAssetSource.getImage(typesRegistry.getFullResourceType(currentResource.getType()).getIconPath(),
				ImageAssetSource.WellKnownImage.notFound16x16);
	}
	
	public int getCurrentResourceLevel() {
		int level = 0;
		Resource currentParent = currentResource;
		while(!currentParent.equals(config.getRootFolder())) {
			level++;
			currentParent = currentParent.getParent();
		}
		return level;
	}
	
	public boolean isResourceAFolder() {
		return currentResource.getType().equals(ResourceTypes.folderType);
	}
	
	public String getOpenedFolderClass() {
		return (ancestors.contains(currentResource) || config.getRootFolder().equals(currentResource))?" treeOpenedFolder":"";
	}
	
	public String getSelectedResourceClass() {
		return (selectedResourceId != null && selectedResourceId == currentResource.getId())?" treeName_Selected" : "";
	}
}
