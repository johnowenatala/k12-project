package cl.k12.document.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.document.dao.DocumentDAO;
import cl.k12.document.entities.Document;

public class DocumentHibernateDAO extends AbstractHibernateSitedDAO<Document, Long> implements
		DocumentDAO {

	public DocumentHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
