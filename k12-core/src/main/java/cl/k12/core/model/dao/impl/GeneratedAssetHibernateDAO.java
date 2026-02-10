package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.GeneratedAssetDAO;
import cl.k12.core.model.entities.GeneratedAsset;

public final class GeneratedAssetHibernateDAO extends AbstractHibernateDAO<GeneratedAsset, Integer> implements GeneratedAssetDAO {

	public GeneratedAssetHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public GeneratedAsset getByPath(String path) {
		try {
			return findByCriteria(Restrictions.eq("path", path)).get(0);
		} catch (Exception e) {
			return null;
		}
	}

}