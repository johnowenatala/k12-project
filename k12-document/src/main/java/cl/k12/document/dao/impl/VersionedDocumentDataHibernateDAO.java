package cl.k12.document.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.document.dao.VersionedDocumentDataDAO;
import cl.k12.document.entities.VersionedDocumentData;

public class VersionedDocumentDataHibernateDAO extends AbstractHibernateSitedDAO<VersionedDocumentData, Long> implements
		VersionedDocumentDataDAO {

	public VersionedDocumentDataHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
