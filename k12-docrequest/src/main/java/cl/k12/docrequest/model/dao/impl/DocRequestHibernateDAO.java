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
import cl.k12.docrequest.model.RequestState;
import cl.k12.docrequest.model.dao.DocRequestDAO;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.model.entities.DocRequestType;

public class DocRequestHibernateDAO extends AbstractHibernateDAO<DocRequest, Long> implements DocRequestDAO {

	public DocRequestHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.docrequest.model.dao.DocRequestDAO#countDocRequestsForSite(cl.k12.core.model.entities.Supporter,
	 * cl.k12.core.model.entities.User, cl.k12.docrequest.model.entities.DocRequestType,
	 * cl.k12.docrequest.model.RequestState)
	 */
	@Override
	public int countDocRequestsForSite(Supporter supporter, Long userId, DocRequestType docRequestType,
			RequestState requestState) {

		Query query = completeSiteQuery("SELECT count(*) ", supporter, userId, docRequestType, requestState);
		Long result = (Long) query.uniqueResult();

		return result.intValue();
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.docrequest.model.dao.DocRequestDAO#countDocRequestsForUser(cl.k12.core.model.entities.User,
	 * cl.k12.core.model.entities.Site, cl.k12.docrequest.model.entities.DocRequestType,
	 * cl.k12.docrequest.model.RequestState)
	 */
	@Override
	public int countDocRequestsForUser(User user, Site site, DocRequestType documentType, RequestState requestState) {
		Criteria crit = session.createCriteria(getPersistentClass());
		completeUserCriteria(crit, user, site, documentType, requestState);
		return getResultSetSize(crit);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.docrequest.model.dao.DocRequestDAO#getDocRequestsForSite(cl.k12.core.model.entities.Supporter,
	 * cl.k12.core.model.entities.User, cl.k12.docrequest.model.entities.DocRequestType,
	 * cl.k12.docrequest.model.RequestState, int, int)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<DocRequest> getDocRequestsForSite(Supporter supporter, Long userId, DocRequestType docRequestType,
			RequestState requestState, int startIndex, int endIndex) {
		Query query = completeSiteQuery("", supporter, userId, docRequestType, requestState);
		
		paginateQuery(query, startIndex, endIndex);
		
		return query.list();

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.docrequest.model.dao.DocRequestDAO#getDocRequestsForUser(cl.k12.core.model.entities.User,
	 * cl.k12.core.model.entities.Site, java.lang.String, cl.k12.docrequest.model.RequestState, int, int)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<DocRequest> getDocRequestsForUser(User user, Site site, DocRequestType docRequestType,
			RequestState requestState, int startIndex, int endIndex) {

		Criteria crit = getPaginatedCriteria(startIndex, endIndex);
		completeUserCriteria(crit, user, site, docRequestType, requestState);

		return crit.addOrder(Order.asc("requestDate")).list();
	}

	private Query completeSiteQuery(String hqlString, Supporter supporter, Long userId, DocRequestType docRequestType,
			RequestState requestState) {
		StringBuilder queryStringBuilder = new StringBuilder(hqlString);
		queryStringBuilder.append(" FROM DocRequest d WHERE (d.site = :supporter ");
		queryStringBuilder.append(" OR exists (FROM School sc WHERE sc = d.site AND sc.supporter = :supporter)) ");
		
		if (userId != null) {
			queryStringBuilder.append(" AND d.owner.id = :userId ");
		}
		if (docRequestType != null) {
			queryStringBuilder.append(" AND d.docRequestType = :docRequestType ");
		}
		if (requestState != null) {
			queryStringBuilder.append(" AND d.requestState = :requestState ");
		}

		Query query = session.createQuery(queryStringBuilder.toString());
		query.setParameter("supporter", supporter);
		
		if (userId != null) {
			query.setParameter("userId", userId.intValue());
		}
		if (docRequestType != null) {
			query.setParameter("docRequestType", docRequestType);
		}
		if (requestState != null) {
			query.setParameter("requestState", requestState);
		}

		return query;

	}

	/**
	 * @param crit
	 * @param user
	 * @param site
	 * @param docRequestType
	 * @param requestState
	 */
	private Criteria completeUserCriteria(Criteria crit, User user, Site site, DocRequestType docRequestType,
			RequestState requestState) {
		crit.add(Restrictions.eq("owner", user)).add(Restrictions.eq("site", site));

		if (docRequestType != null) {
			crit.add(Restrictions.eq("docRequestType", docRequestType));
		}
		if (requestState != null) {
			crit.add(Restrictions.eq("requestState", requestState));
		}
		return crit;
	}

}
