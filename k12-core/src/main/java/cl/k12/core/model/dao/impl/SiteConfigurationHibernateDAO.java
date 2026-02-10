package cl.k12.core.model.dao.impl;

import org.chenillekit.hibernate.daos.GenericDAO;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.entities.SiteConfiguration;

public final class SiteConfigurationHibernateDAO extends AbstractHibernateSitedDAO<SiteConfiguration, Integer> implements GenericDAO<SiteConfiguration,Integer>{

	public SiteConfigurationHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
