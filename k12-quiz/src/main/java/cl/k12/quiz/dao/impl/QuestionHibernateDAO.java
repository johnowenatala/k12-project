package cl.k12.quiz.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.quiz.dao.QuestionDAO;
import cl.k12.quiz.model.entities.Question;

public class QuestionHibernateDAO extends AbstractHibernateDAO<Question, Long> implements
		QuestionDAO {

	public QuestionHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
