package cl.k12.quiz.dao.impl;

import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.core.model.entities.Grade;
import cl.k12.core.model.entities.Subject;
import cl.k12.quiz.dao.UnitDAO;
import cl.k12.quiz.model.entities.Unit;

public class UnitHibernateDAO extends AbstractHibernateDAO<Unit, Integer> implements UnitDAO {

	public UnitHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@Override
	public List<Unit> findFor(Grade grade, Subject subject) {
		return findByQuery("from Unit as unit where unit.grade = :grade and unit.subject = :subject ", 
				new QueryParameter("grade", grade),
				new QueryParameter("subject", subject));
	}

}
