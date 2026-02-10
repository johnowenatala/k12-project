package cl.k12.core.model.dao.impl;

import org.chenillekit.hibernate.daos.GenericDAO;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.entities.ResourceTemplate;

public final class ResourceTemplateHibernateDAO extends AbstractHibernateSitedDAO<ResourceTemplate, Integer> implements GenericDAO<ResourceTemplate,Integer>{

	public ResourceTemplateHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
