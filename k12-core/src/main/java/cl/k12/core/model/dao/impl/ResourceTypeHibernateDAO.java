package cl.k12.core.model.dao.impl;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.ResourceTypeDAO;
import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypeHibernateDAO extends AbstractHibernateDAO<ResourceType, Integer> implements ResourceTypeDAO {

	public ResourceTypeHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public ResourceType findBy(String name, short version) {
		List<ResourceType> resourceTypes = findByCriteria(
				Restrictions.and(
						Restrictions.eq("name", name), 
						Restrictions.eq("version", version)));
		return resourceTypes.isEmpty()?null:resourceTypes.get(0);
	}

}

