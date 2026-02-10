/**
 * $Id: DocRequestTypeHibernateDAO.java 1854 2010-03-22 21:18:08Z reacuna $
 */
package cl.k12.docrequest.model.dao.impl;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.docrequest.model.dao.DocRequestTypeDAO;
import cl.k12.docrequest.model.entities.DocRequestType;

/**
 * @author reacuna
 */
public class DocRequestTypeHibernateDAO extends AbstractHibernateDAO<DocRequestType, Long> implements DocRequestTypeDAO {

	public DocRequestTypeHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.model.dao.DocRequestTypeDAO#getAvailableDocRequestTypes
	 * (cl.k12.core.model.entities.Site)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<DocRequestType> getAvailableDocRequestTypes(Supporter supporter) {

		Criteria crit = session.createCriteria(getPersistentClass());

		crit.add(Restrictions.eq("supporter", supporter)).add(Restrictions.eq("active", true));

		crit.addOrder(Order.asc("name"));

		return crit.list();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.model.dao.DocRequestTypeDAO#getCreatedDocRequestTypes
	 * (cl.k12.core.model.entities.Supporter)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<DocRequestType> getDeactivatedDocRequestTypes(Supporter supporter) {
		Criteria crit = session.createCriteria(getPersistentClass());

		crit.add(Restrictions.eq("supporter", supporter)).add(Restrictions.eq("active", false));

		crit.addOrder(Order.asc("name"));

		return crit.list();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @seecl.k12.docrequest.model.dao.DocRequestTypeDAO#
	 * getUsedAndAvailableDocRequestTypes(cl.k12.core.model.entities.Supporter )
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<DocRequestType> getUsedAndAvailableDocRequestTypes(Supporter supporter) {
		String queryString = "SELECT DISTINCT t FROM DocRequestType t "
				+ "WHERE (t.active = TRUE OR t in "
				+ "(SELECT DISTINCT d.docRequestType FROM DocRequest d )) "
				+ "AND t.supporter.id = :supporter "
				+ "ORDER BY t.name ASC";

		Query query = session.createQuery(queryString);
		query.setEntity("supporter", supporter);
		return query.list();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @seecl.k12.docrequest.model.dao.DocRequestTypeDAO#
	 * getUsedAndAvailableDocRequestTypes(cl.k12.core.model.entities.Supporter ,
	 * cl.k12.core.model.entities.Site, cl.k12.core.model.entities.User)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<DocRequestType> getUsedAndAvailableDocRequestTypes(Supporter supporter, Site site, User user) {
		String queryString = "SELECT DISTINCT t "
				+ "FROM DocRequestType t "
				+ "WHERE (t.active = TRUE OR t in "
				+ "(SELECT DISTINCT d.docRequestType FROM DocRequest d WHERE d.owner = :owner AND d.site = :site)) "
				+ "AND t.supporter.id = :supporter "
				+ "ORDER BY t.name ASC";

		Query query = session.createQuery(queryString);
		query.setEntity("owner", user);
		query.setEntity("site", site);
		query.setEntity("supporter", supporter);
		return query.list();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.model.dao.DocRequestTypeDAO#getDocRequestType(java.
	 * lang.Long)
	 */
	@Override
	public DocRequestType getDocRequestType(Long documentTypeId) {
		Criteria crit = session.createCriteria(getPersistentClass());
		crit.add(Restrictions.idEq(documentTypeId));
		return (DocRequestType) crit.uniqueResult();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.model.dao.DocRequestTypeDAO#getDocRequestType(java.
	 * lang.String, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public DocRequestType getDocRequestType(String name, Supporter supporter) {
		Criteria crit = session.createCriteria(getPersistentClass());

		crit.add(Restrictions.eq("name", name).ignoreCase());
		crit.add(Restrictions.eq("supporter", supporter));

		return (DocRequestType) crit.uniqueResult();
	}
}
