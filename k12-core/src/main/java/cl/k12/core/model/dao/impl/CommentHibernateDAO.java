package cl.k12.core.model.dao.impl;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.CommentDAO;
import cl.k12.core.model.entities.Comment;
import cl.k12.core.model.entities.CommentsContainer;

public final class CommentHibernateDAO extends AbstractHibernateSitedDAO<Comment, Long> implements CommentDAO {

	public CommentHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.CommentDAO#getCleanCommentsOf(cl.k12.core.model.entities.CommentsContainer)
	 */
	@Override
	public List<Comment> getCleanCommentsOf(CommentsContainer commentsContainer) {
		return getCommentsOf(commentsContainer, Restrictions.isNull("spam"));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.CommentDAO#getSpamCommentsOf(cl.k12.core.model.entities.CommentsContainer)
	 */
	@Override
	public List<Comment> getSpamCommentsOf(CommentsContainer commentsContainer) {
		return getCommentsOf(commentsContainer, Restrictions.eq("spam", true));
	}
	
	private List<Comment> getCommentsOf(CommentsContainer commentsContainer, Criterion restriction) {
		Criteria crit = session.createCriteria(getPersistentClass());
		if (restriction != null) {
			crit.add(restriction);
		}
		crit.add(Restrictions.eq("container", commentsContainer));
		return crit.list();
	}
}
