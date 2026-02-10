package cl.k12.core.model.dao.impl;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.CommentsContainerDAO;
import cl.k12.core.model.entities.CommentsContainer;

public final class CommentsContainerHibernateDAO extends AbstractHibernateSitedDAO<CommentsContainer, Long> implements CommentsContainerDAO {

	public CommentsContainerHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.CommentsDAO#getCommentsFor(long, java.lang.String)
	 */
	@Override
	public CommentsContainer getCommentsFor(long forId, String forClass) {
		Criteria crit = session.createCriteria(CommentsContainer.class);
		crit.add(Restrictions.eq("targetId", forId));
		crit.add(Restrictions.eq("targetType", forClass));
		return (CommentsContainer) crit.uniqueResult();
	}

}
