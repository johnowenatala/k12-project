package cl.k12.core.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.Person;
import cl.k12.core.model.entities.User;

public interface PersonDAO extends GenericDAO<Person, Long> {

	Person getPersonFor(User user);
	
	Person getPersonFor(AnonymousUser anonymousUser);
	
}
