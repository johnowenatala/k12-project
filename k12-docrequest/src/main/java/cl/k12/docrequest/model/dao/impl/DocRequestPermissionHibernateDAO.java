/**
 * $Id: DocRequestPermissionHibernateDAO.java 1876 2010-03-25 21:33:07Z reacuna $
 */
package cl.k12.docrequest.model.dao.impl;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.docrequest.model.dao.DocRequestPermissionDAO;
import cl.k12.docrequest.model.entities.DocRequestPermission;

/**
 * @author reacuna
 * 
 */
public class DocRequestPermissionHibernateDAO extends AbstractHibernateDAO<DocRequestPermission, Long> implements
		DocRequestPermissionDAO {

	public DocRequestPermissionHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.model.dao.DocRequestPermissionDAO#getUsersForSupporter(cl.k12.core.model.entities.Supporter)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<User> getUsersForSupporter(Supporter supporter) {
		String queryString = "SELECT dp.user From DocRequestPermission dp WHERE dp.site = :site ORDER BY dp.user.displayName ASC";

		Query query = session.createQuery(queryString);
		query.setEntity("site", supporter);
		return query.list();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.docrequest.model.dao.DocRequestPermissionDAO#removeUserPermission(cl.k12.core.model.entities.User,
	 * cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public void removeUserPermission(User user, Supporter supporter) {
		Criteria crit = session.createCriteria(getPersistentClass());
		crit.add(Restrictions.eq("user", user)).add(Restrictions.eq("site", supporter));

		DocRequestPermission docRequestPermission = (DocRequestPermission) crit.uniqueResult();
		doDelete(docRequestPermission);
	}

	/* (non-Javadoc)
	 * @see cl.k12.docrequest.model.dao.DocRequestPermissionDAO#getDocRequestPermission(cl.k12.core.model.entities.User, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public DocRequestPermission getDocRequestPermission(User user, Supporter supporter) {
		Criteria crit = session.createCriteria(getPersistentClass());
		crit.add(Restrictions.eq("user", user)).add(Restrictions.eq("site", supporter));
		
		return (DocRequestPermission) crit.uniqueResult();
	}

	/* (non-Javadoc)
	 * @see cl.k12.docrequest.model.dao.DocRequestPermissionDAO#giveUserPermission(cl.k12.core.model.entities.User, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public void giveUserPermission(User user, Supporter supporter) {

		DocRequestPermission docRequestPermission = new DocRequestPermission();
		docRequestPermission.setSite(supporter);
		docRequestPermission.setUser(user);
		doSave(docRequestPermission);
		
	}

}
