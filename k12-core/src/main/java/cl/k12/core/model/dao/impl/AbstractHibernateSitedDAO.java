package cl.k12.core.model.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.hibernate.ObjectNotFoundException;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.Site;

public abstract class AbstractHibernateSitedDAO<T, ID extends Serializable>
		extends AbstractHibernateDAO<T, ID> implements SitedGenericDAO<T, ID> {

	protected Site site;

	public AbstractHibernateSitedDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public void setSite(Site site) {
		this.site = site;
	}

	public T retrieveOnSite(ID id, Site site) {
		List<T> results = findByCriteria(Restrictions.and(Restrictions.idEq(id),
				Restrictions.eq(getSitePropertyName(), site)));
		if (results.size()>0) {
			T t = results.get(0);
			return t;
		}
		throw new ObjectNotFoundException(id,getPersistentClass().getName());
	}
	
	public T retrieveOnThisSite(ID id) {
		return retrieveOnSite(id, site);
	}
	
	public List<T> findAllOnSite(Site site) {
		return findByCriteria(Restrictions.eq(getSitePropertyName(), site));
	}
	
	public List<T> findAllOnThisSite() {
		return findAllOnSite(site);
	}
	
	protected String getSitePropertyName() {
		return "site";
	}
	
}
