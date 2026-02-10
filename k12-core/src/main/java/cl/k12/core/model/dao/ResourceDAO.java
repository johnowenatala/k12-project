package cl.k12.core.model.dao;

import java.util.List;

import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;

public interface ResourceDAO extends SitedGenericDAO<Resource, Long> {

	public List<Resource> listFoldersContaining(Folder where, List<ResourceType> types, boolean includeSubfolders);

	public List<Resource> listResources(Folder parentFolder, List<ResourceType> types, boolean includeSubfolders);
	
}
