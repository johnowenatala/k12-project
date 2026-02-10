package cl.k12.core.extensions.folder.pages;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.extensions.folder.ipages.IFolderPage;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.ImageAssetSource;
import cl.k12.core.services.ResourceManager;

public class FolderPage implements IFolderPage {

	private Folder folder = null;
	
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private ImageAssetSource imageAssetSource;
	
	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.folder.pages.IFolderPage#setFolder(cl.k12.core.extensions.folder.entities.Folder)
	 */
	public void setFolder(Folder folder) {
		this.folder = folder;
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.folder.pages.IFolderPage#getName()
	 */
	public String getName() {
		if (folder == null) {
			return null;
		}
		return folder.getName();
	}
	
	public Asset getTypeIcon() {
		return imageAssetSource.getImage(child.getType().getIconPath(),ImageAssetSource.WellKnownImage.notFound32x32);
	}
	
	@Property
	private Resource child;
	
	public Collection<Resource> getChildren() {
		if (folder == null || folder.children().isEmpty()) {
			return Collections.emptyList();
		}
		
		List<Resource> result = new ArrayList<Resource>(folder.children().size());
		try {
			for (Resource resource : folder.children()) {
				if (!folder.equals(resource) && (!resource.isVersioned() || resourceManager.hasCurrentVersion(resource) ) ) {
						result.add(resourceManager.get(resource));
				}
			}
		} catch (Exception e) {
			return Collections.emptyList();
		}
		return result;
	}
}
