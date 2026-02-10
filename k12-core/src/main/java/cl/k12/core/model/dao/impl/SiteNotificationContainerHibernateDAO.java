package cl.k12.core.model.dao.impl;

import org.hibernate.Query;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.SiteNotificationContainerDAO;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotificationContainer;

public class SiteNotificationContainerHibernateDAO extends AbstractHibernateDAO<SiteNotificationContainer, Long>
		implements SiteNotificationContainerDAO {

	public SiteNotificationContainerHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@Override
	public SiteNotificationContainer getContainerFor(Site site) {
		String queryString = "from SiteNotificationContainer as siteNotificationContainer where siteNotificationContainer.owner = :site ";

		Query q = this.session.createQuery(queryString);
		q.setParameter("site", site);

		SiteNotificationContainer container = (SiteNotificationContainer) q.uniqueResult();

		if (container == null) {
			container = createSiteNotificationContainer(site);
		}

		return container;
	}

	private SiteNotificationContainer createSiteNotificationContainer(Site site) {
		SiteNotificationContainer siteNotificationContainer = new SiteNotificationContainer();
		siteNotificationContainer.setOwner(site);
		return siteNotificationContainer;
	}

}
