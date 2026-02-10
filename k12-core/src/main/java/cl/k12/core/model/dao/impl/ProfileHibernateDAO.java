package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.ProfileDAO;
import cl.k12.core.model.entities.Profile;

public final class ProfileHibernateDAO extends AbstractHibernateDAO<Profile, Integer> implements ProfileDAO {

	public ProfileHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
