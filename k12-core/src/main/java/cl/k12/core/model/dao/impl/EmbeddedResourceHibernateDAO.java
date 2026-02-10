package cl.k12.core.model.dao.impl;

import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.EmbeddedResourceDAO;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.Resource;

public final class EmbeddedResourceHibernateDAO extends
		AbstractHibernateSitedDAO<EmbeddedResource, Long> implements EmbeddedResourceDAO {

	public EmbeddedResourceHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}
	
	public List<EmbeddedResource> findOrphans(Resource resource) {
		return findByQuery("from EmbeddedResource er where er.resource = :resource and er.embeddedResourceContainer is null",
				new QueryParameter("resource",resource));
	}
}
