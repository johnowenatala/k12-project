package cl.k12.core.model.dao;

import java.util.List;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.entities.Resource;


public interface ResourceIndexDAO {
	boolean checkAncestor(Resource resource, Folder ancestor);
	
	void updateResourceAncestors(Resource resource) throws DatabaseException;

	void insertResourceIndex(Resource newResource) throws DatabaseException;
	
	public List<Resource> listAncestors(Resource resource) throws DatabaseException;
	
	public List<Resource> listAncestors(long resourceId) throws DatabaseException;
}
