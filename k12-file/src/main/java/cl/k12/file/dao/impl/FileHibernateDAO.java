package cl.k12.file.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.file.dao.FileDAO;
import cl.k12.file.entities.File;

public class FileHibernateDAO extends AbstractHibernateSitedDAO<File, Long> implements
		FileDAO {

	public FileHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
