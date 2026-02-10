package cl.k12.file.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.file.dao.VersionedFileDataDAO;
import cl.k12.file.entities.VersionedFileData;

public class VersionedFileDataHibernateDAO extends AbstractHibernateSitedDAO<VersionedFileData, Long> implements
		VersionedFileDataDAO {

	public VersionedFileDataHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
