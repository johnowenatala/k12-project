package cl.k12.core.model.dao.impl;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.PersonDAO;
import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.Person;
import cl.k12.core.model.entities.User;

public final class PersonHibernateDAO extends AbstractHibernateDAO<Person, Long> implements PersonDAO {

	private Session session;
	
	public PersonHibernateDAO(Logger logger, Session session) {
		super(logger, session);
		this.session = session;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.PersonDAO#getPersonFor(cl.k12.core.model.entities.User)
	 */
	@Override
	public Person getPersonFor(User user) {
		Criteria crit = session.createCriteria(getPersistentClass());
		crit.add(Restrictions.eq("user", user));
		return (Person)crit.uniqueResult();
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.PersonDAO#getPersonFor(cl.k12.core.model.entities.AnonymousUser)
	 */
	@Override
	public Person getPersonFor(AnonymousUser anonymousUser) {
		Criteria crit = session.createCriteria(getPersistentClass());
		crit.add(Restrictions.eq("anonymousUser", anonymousUser));
		return (Person)crit.uniqueResult();
	}
	
	
}
