package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.SiteNotificationDAO;
import cl.k12.core.model.entities.SiteNotification;

public final class SiteNotificationHibernateDAO extends AbstractHibernateDAO<SiteNotification, Long> implements SiteNotificationDAO {

	public SiteNotificationHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}


}
