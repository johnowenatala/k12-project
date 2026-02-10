package cl.k12.core.services.impl;

import org.apache.tapestry5.hibernate.HibernateSessionManager;

import cl.k12.core.model.entities.Site;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.SiteLoader;

public class SiteLoaderImpl implements SiteLoader {

	private Site site;


	public SiteLoaderImpl(HibernateSessionManager hsm, String hostname, DAOFactory daoFactory) {
//		if (hostname == null) {
//			site = null;
//		} else {
//			Query query = hsm.getSession()
//					.createQuery(" FROM Site as site WHERE :hostname in elements(site.hostnames)");
//			query.setParameter("hostname", hostname);
//			site = (Site) query.uniqueResult();
//		}
		site = hostname == null ? null : daoFactory.getSiteDAO().findByHostname(hostname);
//		site = HibernateUtils.unproxy(site);
	}

		
	public Site getThisSite() {
		return site;
	}

//	@Override
//	public List<Site> getReversedFriends(Site site, boolean trusted) {
//		return siteDAO.findReverseFriends(site, trusted);
//	}

}
