package cl.k12.core.extensions.folder.dao;

import java.util.List;

import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.dao.SitedGenericDAO;

public interface FolderDAO extends SitedGenericDAO<Folder, Long>{

	public List<Folder> findRootFoldersOnThisSite();
}

