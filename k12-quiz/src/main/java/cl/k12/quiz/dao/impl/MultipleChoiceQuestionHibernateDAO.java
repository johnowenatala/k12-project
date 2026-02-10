/**
 * $Id: MultipleChoiceQuestionHibernateDAO.java 2571 2010-12-13 19:46:35Z john $
 */
package cl.k12.quiz.dao.impl;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.quiz.dao.MultipleChoiceQuestionDAO;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;

/**
 * @author john
 * 
 */
public class MultipleChoiceQuestionHibernateDAO extends AbstractHibernateDAO<MultipleChoiceQuestion, Long> implements
		MultipleChoiceQuestionDAO {

	public MultipleChoiceQuestionHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/* (non-Javadoc)
	 * @see cl.k12.quiz.dao.MultipleChoiceQuestionDAO#countSections(cl.k12.quiz.model.entities.MultipleChoiceQuestion)
	 */
	@Override
	public int countSections(MultipleChoiceQuestion question) {
		Criteria criteria = session.createCriteria(MultipleChoiceQuizSection.class);
		criteria.createAlias("questions", "qs").add(Restrictions.eq("qs.id", question.getId()));
		return getResultSetSize(criteria);
	}
}
