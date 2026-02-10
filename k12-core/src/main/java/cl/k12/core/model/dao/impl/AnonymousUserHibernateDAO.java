package cl.k12.core.model.dao.impl;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.AnonymousUserDAO;
import cl.k12.core.model.entities.AnonymousUser;

public final class AnonymousUserHibernateDAO extends AbstractHibernateDAO<AnonymousUser, Long> implements AnonymousUserDAO {

	private Session session;
	
	public AnonymousUserHibernateDAO(Logger logger, Session session) {
		super(logger, session);
		this.session = session;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.AnonymousUserDAO#findByNameAndEmail(java.lang.String, java.lang.String)
	 */
	@Override
	public AnonymousUser findByNameAndEmail(String name, String email) {
		Criteria crit = session.createCriteria(getPersistentClass());
		crit.add(Restrictions.eq("name", name));
		crit.add(Restrictions.eq("emailAddress", email));
		return (AnonymousUser) crit.uniqueResult();
	}

}
