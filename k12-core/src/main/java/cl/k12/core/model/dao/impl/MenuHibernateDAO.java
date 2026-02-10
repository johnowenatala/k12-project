package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.MenuDAO;
import cl.k12.core.model.entities.Menu;

public final class MenuHibernateDAO extends AbstractHibernateSitedDAO<Menu, Long> implements MenuDAO {

	public MenuHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
