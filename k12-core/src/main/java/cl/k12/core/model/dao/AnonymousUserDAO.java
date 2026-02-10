package cl.k12.core.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.AnonymousUser;

public interface AnonymousUserDAO extends GenericDAO<AnonymousUser, Long> {

	AnonymousUser findByNameAndEmail(String name, String email);
	
}
