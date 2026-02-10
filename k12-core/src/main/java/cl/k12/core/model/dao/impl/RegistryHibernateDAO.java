package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.RegistryDAO;
import cl.k12.core.model.entities.Registry;

public final class RegistryHibernateDAO extends AbstractHibernateSitedDAO<Registry, Long> implements RegistryDAO {

	public RegistryHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
