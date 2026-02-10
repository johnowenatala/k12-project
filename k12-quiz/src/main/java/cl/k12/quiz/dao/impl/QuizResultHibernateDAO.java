package cl.k12.quiz.dao.impl;

import java.util.List;

import org.hibernate.Query;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.quiz.dao.QuizResultDAO;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.Result;

public class QuizResultHibernateDAO extends AbstractHibernateDAO<Result, Long> implements
		QuizResultDAO {

	public QuizResultHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	private static final String findResultsQuery = "FROM Result r WHERE r.quiz = :quiz AND r.completedAt is not null";

	/* (non-Javadoc)
	 * @see cl.k12.quiz.dao.QuizResultDAO#findFor(cl.k12.quiz.model.entities.Quiz)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<Result> findFor(Quiz quiz) {
		return (List<Result>)session.createQuery(findResultsQuery).setParameter("quiz", quiz).list();
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public List<Result> findFor(Quiz quiz,int startIndex, int endIndex) {
		return (List<Result>)paginateQuery(session.createQuery(findResultsQuery).setParameter("quiz", quiz),startIndex,endIndex).list();
	}

	@Override
	public int countResultsFor(Quiz quiz) {
		Query query = session.createQuery("SELECT count(*) "+findResultsQuery).setParameter("quiz", quiz);
		Long result = (Long) query.uniqueResult();

		return result.intValue();
	}
	
}
