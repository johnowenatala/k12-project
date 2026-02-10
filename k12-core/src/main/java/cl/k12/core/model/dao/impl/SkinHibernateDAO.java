package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.SkinDAO;
import cl.k12.core.model.entities.Skin;

public final class SkinHibernateDAO extends AbstractHibernateDAO<Skin, Integer> implements SkinDAO {

	public SkinHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
