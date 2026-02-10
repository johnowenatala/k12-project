package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.FileDAO;
import cl.k12.core.model.entities.RealFileImpl;

public final class FileHibernateDAO extends AbstractHibernateDAO<RealFileImpl, Long> implements FileDAO {

	public FileHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}