package cl.k12.core.model.dao.impl;

import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.UserSiteRelationshipDAO;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.model.entities.UserSiteRelationship;

public final class UserSiteRelationshipHibernateDAO extends AbstractHibernateDAO<UserSiteRelationship, Integer> implements UserSiteRelationshipDAO {

	public UserSiteRelationshipHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.UserSiteRelationshipDAO#getUserSiteRelationshipFor(cl.k12.core.model.entities.User, cl.k12.core.model.entities.Site)
	 */
	@Override
	public UserSiteRelationship getUserSiteRelationshipFor(User user, Site site) {
		String hqlString = "SELECT usr FROM UserSiteRelationship usr WHERE usr.user = :user AND usr.site = :site";
		List<UserSiteRelationship> usrs = findByQuery(hqlString,new QueryParameter("user", user),new QueryParameter("site", site));
		if (usrs == null || usrs.isEmpty()) {
			return null;
		}
		if (usrs.size() > 1) {
			logger.error("El usuario y el sitio ("+user+","+site+") están relacionados por más de un UserSiteRelationship");
		}
		return usrs.get(0);
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.UserSiteRelationshipDAO#getIndirectRelationships(cl.k12.core.model.entities.User, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public List<UserSiteRelationship> getIndirectRelationships(User user, Supporter supporter) {
		String hqlString = "FROM UserSiteRelationship usr WHERE usr.user = :user AND " +
				"(usr.site = :supporter OR (usr.site in (SELECT sc FROM School sc WHERE sc.supporter = :supporter)))";
		return findByQuery(hqlString, new QueryParameter("user", user), new QueryParameter("supporter", supporter));
	}
}
