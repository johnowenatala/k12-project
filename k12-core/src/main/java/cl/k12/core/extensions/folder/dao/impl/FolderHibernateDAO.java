package cl.k12.core.extensions.folder.dao.impl;

import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.extensions.folder.dao.FolderDAO;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;

public final class FolderHibernateDAO extends AbstractHibernateSitedDAO<Folder, Long> implements FolderDAO {

	public FolderHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public List<Folder> findRootFoldersOnThisSite() {
		return findByQuery("FROM Folder as this WHERE site = :site AND this.id = parent_id", 
				new QueryParameter("site",site));
	}

}

