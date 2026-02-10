package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.MenuItemDAO;
import cl.k12.core.model.entities.MenuItem;

public final class MenuItemHibernateDAO extends AbstractHibernateSitedDAO<MenuItem, Long> implements MenuItemDAO {

	public MenuItemHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
