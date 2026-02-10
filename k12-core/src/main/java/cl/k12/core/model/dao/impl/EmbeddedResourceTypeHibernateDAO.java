package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.EmbeddedResourceTypeDAO;
import cl.k12.core.model.entities.EmbeddedResourceType;

public final class EmbeddedResourceTypeHibernateDAO extends AbstractHibernateDAO<EmbeddedResourceType, Integer> implements EmbeddedResourceTypeDAO {

	public EmbeddedResourceTypeHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}

