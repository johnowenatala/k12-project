package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.SubjectDAO;
import cl.k12.core.model.entities.Subject;

public final class SubjectHibernateDAO extends AbstractHibernateDAO<Subject, Integer> implements SubjectDAO {

	public SubjectHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
