package cl.k12.quiz.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.quiz.dao.QuizDAO;
import cl.k12.quiz.model.entities.Quiz;

public class QuizHibernateDAO extends AbstractHibernateSitedDAO<Quiz, Long> implements
		QuizDAO {

	public QuizHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
