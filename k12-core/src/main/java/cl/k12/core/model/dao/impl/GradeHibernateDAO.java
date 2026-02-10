package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.GradeDAO;
import cl.k12.core.model.entities.Grade;

public final class GradeHibernateDAO extends AbstractHibernateDAO<Grade, Integer> implements GradeDAO {

	public GradeHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
