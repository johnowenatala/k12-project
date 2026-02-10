/**
 * $Id: DocRequestActivationHibernateDAO.java 1943 2010-04-09 22:41:23Z reacuna $
 */
package cl.k12.docrequest.model.dao.impl;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.core.model.entities.Supporter;
import cl.k12.docrequest.model.dao.DocRequestActivationDAO;
import cl.k12.docrequest.model.entities.DocRequestActivation;

/**
 * 
 */
public class DocRequestActivationHibernateDAO extends AbstractHibernateDAO<DocRequestActivation, Integer> implements
		DocRequestActivationDAO {

	/**
	 * @param logger
	 * @param session
	 */
	public DocRequestActivationHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.model.dao.DocRequestActivationDAO#retrieveActivation
	 * (cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public DocRequestActivation retrieveActivation(Supporter supporter) {
		Criteria criteria = session.createCriteria(getPersistentClass());

		criteria.add(Restrictions.eq("supporter", supporter));

		return (DocRequestActivation) criteria.uniqueResult();
	}
}
