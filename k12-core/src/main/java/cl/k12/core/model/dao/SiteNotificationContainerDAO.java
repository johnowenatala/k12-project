package cl.k12.core.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotificationContainer;

public interface SiteNotificationContainerDAO extends GenericDAO<SiteNotificationContainer, Long> {
	
	/***
	 * 
	 * @param site
	 * @return
	 */
	SiteNotificationContainer getContainerFor(Site site);
	
}