/**
 * $Id: PersonManagerImpl.java 3022 2011-05-09 23:03:01Z raul $
 */
package cl.k12.core.services.impl;

import cl.k12.core.model.dao.AnonymousUserDAO;
import cl.k12.core.model.dao.PersonDAO;
import cl.k12.core.model.dao.impl.AnonymousUserHibernateDAO;
import cl.k12.core.model.dao.impl.PersonHibernateDAO;
import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.Person;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.PersonManager;

/**
 * @author raul
 *
 */
public class PersonManagerImpl implements PersonManager {

	private DAOFactory daoFactory;
	
	private PersonDAO personDAO;
	
	/**
	 * @param daoFactory
	 */
	public PersonManagerImpl(DAOFactory daoFactory) {
		this.daoFactory = daoFactory;
		this.personDAO = daoFactory.getGenericDAO(PersonHibernateDAO.class);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.PersonManager#getPersonFor(cl.k12.core.model.entities.User)
	 */
	@Override
	public Person getOrCreatePersonFor(User user) {
		Person person = personDAO.getPersonFor(user);
		if (person == null) {
			person = new Person(user);
			personDAO.doSave(person);
		}
		return person;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.PersonManager#getPersonFor(cl.k12.core.model.entities.AnonymousUser)
	 */
	@Override
	public Person getOrCreatePersonFor(AnonymousUser anonymousUser) {
		AnonymousUserDAO dao = daoFactory.getGenericDAO(AnonymousUserHibernateDAO.class);
		AnonymousUser au = dao.findByNameAndEmail(anonymousUser.getName(), anonymousUser.getEmailAddress());
		if (au == null) {
			au = dao.doSave(anonymousUser);
		}
		Person person = personDAO.getPersonFor(au);
		if (person == null) {
			person = new Person(au);
			personDAO.doSave(person);
		}
		return person;
	}

}
