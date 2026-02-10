package cl.k12.core.model.dao.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.SiteDAO;
import cl.k12.core.model.entities.MainSite;
import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.util.SafeCast;

public final class SiteHibernateDAO extends AbstractHibernateDAO<Site, Integer>
		implements SiteDAO {

	public SiteHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public Site findByHostname(String hostname) {
		String queryString = "FROM Site as site WHERE :hostname in elements(site.hostnames) ";
		
		return (Site)session.createQuery(queryString).setString("hostname",hostname).uniqueResult();
		
		
//		List<Site> sites = findByQuery(queryString, new QueryParameter("hostname",
//				hostname));
//
//		if (sites.isEmpty()) {
//			return null;
//		}
//		return sites.get(0);
	}

	@Override
	public List<Site> findDescendantSites(Site site) {
		
		if (SafeCast.is(site, MainSite.class)) {
			return findAll();
		}
		if (SafeCast.is(site, Supporter.class)) {
			return new ArrayList<Site>(SafeCast.cast(site,Supporter.class).getSchools());
		}
		return Collections.emptyList();
	}
	@Override
	public List<Site> findAscendantSites(Site site) {
		if (SafeCast.is(site, MainSite.class)) {
			return Collections.emptyList();
		}
		List<Site> ascendants = new ArrayList<Site>();
		ascendants.add(findMainSite());
		if (SafeCast.is(site, School.class)) {
			ascendants.add(SafeCast.cast(site,School.class).getSupporter());
		}
		return ascendants;
	}
	
	@Override
	public List<Site> findSiblingSites(Site site) {
		if (SafeCast.is(site, School.class)) {
			School school = SafeCast.cast(site);
			return findByQuery("FROM School s WHERE s.supporter = :sup AND s != :this", new QueryParameter("sup", school.getSupporter()), new QueryParameter("this", site));
		}
		return Collections.emptyList();
	}
	@Override
	public List<Site> findRelatedSites(Site site) {
		List<Site> related = new ArrayList<Site>();
		related.addAll(findDescendantSites(site));
		related.addAll(findAscendantSites(site));
		related.addAll(findSiblingSites(site));
		return related;
	}
	
	@Override
	public MainSite findMainSite() {
		return (MainSite)session.createQuery("FROM MainSite").uniqueResult();
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.SiteDAO#findAllSupporters()
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<Supporter> findAllSupporters() {
		return (List<Supporter>)session.createQuery("FROM Supporter").list();
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.SiteDAO#findOrphanSchools()
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<School> findOrphanSchools() {
		return (List<School>)session.createQuery("FROM School s WHERE s.supporter IS NULL").list();
	}
}
