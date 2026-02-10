package cl.k12.core.model.dao.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.UserDAO;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.util.Encrypter;
import cl.k12.core.util.FormatUtils;
import cl.k12.core.util.RutFormat;

public final class UserHibernateDAO extends AbstractHibernateSitedDAO<User, Integer> implements UserDAO {

	public UserHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@Override
	public User doSave(User user) {
		return super.doSave(user);
	}

	@Override
	public User find(String username, String plainPassword) {
		Site site = this.site;
//		String loginHQLString = "FROM User u WHERE u.username = :username AND u.password = :password AND " + //nombre de usuario y contraseña 
//				"( exists (FROM UserSiteRelationship usr WHERE usr.user = u AND usr.site = :site) " + // que el usuario pertenezca al sitio
//				"OR exists (FROM UserSiteRelationship usr, MainSite ms WHERE usr.user = u AND usr.site = ms) " + // o pertenezca a k12
//				"OR exists (FROM UserSiteRelationship usr, School s WHERE usr.user = u AND usr.site = s.supporter AND s = :site) " + // o a un supporter de este sitio
//				") ";
		RutFormat rf = FormatUtils.getRutFormat();
		if (rf.looksLikeRut(username)) {
			username = rf.format(username);
		}
		String loginHQLString = "SELECT usr.user FROM UserSiteRelationship usr WHERE " +
				" (usr.user.username = :username OR usr.user.email = :username OR usr.user.rut = :username ) AND " + //nombre de usuarios y alternativas
				"usr.user.password = :password AND " + // contraseña 
				"( usr.site = :site " + // que el usuario pertenezca al sitio
				"OR exists (FROM MainSite ms WHERE usr.site = ms) " + // o pertenezca a k12
				"OR exists (FROM School s WHERE usr.site = s.supporter AND s = :site) " + // o a un supporter de este sitio
				") ";
		List<User> rets = findByQuery(loginHQLString,
				new QueryParameter("username", username),
				new QueryParameter("password", Encrypter.SHA256(plainPassword)),
				new QueryParameter("site", site)
		);
		return rets.isEmpty() ? null : rets.get(0);
	}
	@Override
	public User find(String username) {
		Site site = this.site;
		String loginHQLString = "SELECT usr.user FROM UserSiteRelationship usr WHERE usr.user.username = :username AND " + //solo nombre de usuario  
		"( usr.site = :site " + // que el usuario pertenezca al sitio
		"OR exists (FROM MainSite ms WHERE usr.site = ms) " + // o pertenezca a k12
		"OR exists (FROM School s WHERE usr.site = s.supporter AND s = :site) " + // o a un supporter de este sitio
		") ";
		List<User> rets = findByQuery(loginHQLString,
				new QueryParameter("username", username),
				new QueryParameter("site", site)
		);
		return rets.isEmpty() ? null : rets.get(0);
	}
	@Override
	public User findByEmail(String email) {
		Site site = this.site;
		String loginHQLString = "SELECT usr.user FROM UserSiteRelationship usr WHERE usr.user.email = :email AND " + //solo nombre de usuario  
				"( usr.site = :site " + // que el usuario pertenezca al sitio
				"OR exists (FROM MainSite ms WHERE usr.site = ms) " + // o pertenezca a k12
				"OR exists (FROM School s WHERE usr.site = s.supporter AND s = :site) " + // o a un supporter de este sitio
				") ";
		List<User> rets = findByQuery(loginHQLString,
				new QueryParameter("email", email),
				new QueryParameter("site", site)
				);
		return rets.isEmpty() ? null : rets.get(0);
	}

	@Override
	public List<User> findUsersStartingWith(String search, int limit, Set<User> filterList) {
		if (limit < 1) {
			throw new IllegalArgumentException("limit must be greater or equals than 1");
		}
		search = prepareSearchForStartingWithComparation(search);
		String query = "SELECT usr.user FROM UserSiteRelationship usr " +
						"WHERE usr.site = :site AND usr.user.active = true AND " + //usuario relacionado con este sitio, activo
						getHQLConditionForStartingWith("usr.user") + // y que empiece con ...
						(filterList != null && filterList.size() > 0 ? " AND usr.user NOT IN (:filterList) " : ""); //a excepcion de estos
		
		List<QueryParameter> parameters = new ArrayList<QueryParameter>();
		
		parameters.add(new QueryParameter("site", this.site));
		parameters.add(new QueryParameter("search", search));
		
		if (filterList != null && filterList.size() > 0) {
			parameters.add(new QueryParameter("filterList", filterList));
		}
		return findByQuery(query, 0, limit, parameters);
	}

	@Override
	public List<User> findAccesibleUsersStartingWith(User currentUser, String search, int limit) {
		if (limit < 1) {
			throw new IllegalArgumentException("limit must be greater or equals than 1");
		}
		search = prepareSearchForStartingWithComparation(search);
		
		String query = "SELECT usr.user FROM UserSiteRelationship usr " +
				"WHERE usr.user.active = true AND " + //activos
				getHQLConditionForStartingWith("usr.user") + //que empiecen con ...
				"AND ( " + //y que tengan cierta relacion "por sitio" con el usuario actual, como:
				//un sitio comun
				"exists (FROM UserSiteRelationship usr1, UserSiteRelationship usr2 " + //tomamos 2 relaciones
				"	WHERE usr1.user = usr.user AND usr2.user = :currentUser" + //de los 2 usuarios relevantes
				"	AND usr1.site = usr2.site ) " + // y vemos que tengan el mismo sitio
				// o relacionados con school-supporter
				"OR exists (FROM UserSiteRelationship usr1, UserSiteRelationship usr2, School sc " + //tomamos 2 relaciones y una escuela
				"	WHERE usr1.user = usr.user AND usr2.user = :currentUser " + //de los 2 usuarios relevantes
				"	AND ( (usr1.site = sc " + // y vemos que la relacion de uno sea con una escuela
				"		AND usr2.site = sc.supporter) OR " + // que tiene como supporter el sitio en la otra relacion
				"		(usr2.site = sc AND usr1.site = sc.supporter)" +//o viceversa
				"	)" + //cierre de la condicion de school-supporter o vicecersa
				")" + //cierre del caso school-supporter
				//o relacionados school-school para un mismo supporter
				"OR exists (FROM UserSiteRelationship usr1, UserSiteRelationship usr2, School sc1, School sc2 " + //tomamos 2 relaciones y dos escuelas
				"	WHERE usr1.user = usr.user AND usr2.user = :currentUser " + //de los 2 usuarios relevantes
				"	AND usr1.site = sc1 AND usr2.site = sc2 " + // y vemos que las relaciones sean con escuelas
				"	AND sc1.supporter = sc2.supporter " + // que tienen el mismo supporter
				")" + //cierre del caso school-supporter
				//o que alguno de los 2 tenga relacion con k12 (MainSite)
				"OR exists (FROM UserSiteRelationship usrk12, MainSite ms " + //obtenemos las entidades relevantes
				"	WHERE usrk12.site = ms " + // vemos que la relacion sea con k12
				"	AND (usrk12.user = usr.user OR usrk12.user = :currentUser)" + //y chequeamos que en el otro extremo haya uno de los 2 usuarios
				")" +
				") " + //cierre del gran AND
				"ORDER BY ABS(usr.site.id - :currentSiteId) ASC"; //finalmente, ordenado por distancia a ESTE sitio  
		return findByQuery(query,0,limit,
				new QueryParameter("currentUser",currentUser),
				new QueryParameter("search",search),
				new QueryParameter("currentSiteId",site.getId())
				);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.UserDAO#findAccesibleUsersStartingWith(cl.k12.core.model.entities.Supporter, java.lang.String, int)
	 */
	@Override
	public List<User> findAccesibleUsersStartingWith(Supporter supporter, String search, int limit) {
		if (supporter == null) {
			throw new IllegalArgumentException("supporter cannot be null");
		}
		if (limit < 1) {
			throw new IllegalArgumentException("limit must be greater or equals than 1");
		}
		search = prepareSearchForStartingWithComparation(search);
		String query = "SELECT usr.user FROM UserSiteRelationship usr, Supporter sup " +
				"WHERE usr.user.active = true AND " + //activos
				getHQLConditionForStartingWith("usr.user") + //que empiecen con ...
				"AND sup = :supporter " +
				"AND ( " +
				//cuyo sitio sea:
				"usr.site = sup OR " + //este sostenedor 
				"usr.site IN elements(sup.schools) " + //o alguna escuela cuyo sostenedor sea este sostenedor
				") ";
				//"ORDER BY usr.user.lastName ASC ";
		return findByQuery(query,0,limit,
				new QueryParameter("search",search),
				new QueryParameter("supporter",supporter)
				);
	}
	
	/**
	 * Entrega el argumento search listo para ser usado como contraparte en un like,
	 * significando "empieza con" el search pasado.
	 * @param search
	 * @return
	 * @throws IllegalArgumentException
	 */
	private String prepareSearchForStartingWithComparation(String search) throws IllegalArgumentException {
		if (search == null || search.length() < 1) {
			throw new IllegalArgumentException("search string cannot be null or empty");
		}
		search = search.replace("\\", "");
		search = search.replace("%", "\\%");
		search = search.replace("_", "\\_");
		return search + "%";
	}
	
	/**
	 * Entrega la condición de que el usuario "empieza con" el parametro
	 * :search, que se debe aprovicionar (luego de ser procesado por
	 * {@link #prepareSearchForStartingWithComparation(String)}.
	 * 
	 * @param userAlias
	 * @return
	 */
	private String getHQLConditionForStartingWith(String userAlias) {
		String queryPart = " (" +
		userAlias+".username LIKE :search OR " +
		userAlias+".displayName LIKE :search OR " +
//		userAlias+".firstName LIKE :search OR " +
		userAlias+".lastName LIKE :search OR " +
		userAlias+".secondLastName LIKE :search OR " +
		"CONCAT("+userAlias+".firstName,' ',"+userAlias+".lastName) LIKE :search " +
		") ";
		return queryPart;
	}
	
	@Override
	public User findByUsernameFromAnySite(String username, String sitehostname) {
		return (User) session.createQuery("SELECT usr.user " +
				"FROM UserSiteRelationship usr " +
				"WHERE :sitehostname in elements(usr.site.hostnames) " +
				"AND usr.user.username = :username" +
				"AND usr.user.active = true ").
			setString("sitehostname", sitehostname).
			setString("username",username).
			uniqueResult();
		
//		User baseUser = new User();
//		baseUser.setUsername(username);
//		baseUser.setActive(true);
//
//		Example userExample = Example.create(baseUser).enableLike(MatchMode.EXACT);
//
//		Query siteQuery = session.createQuery("FROM Site site WHERE :sitehostname in elements(hostnames)");
//		siteQuery.setString("sitehostname", sitehostname);
//
//		Site resultSite = (Site) siteQuery.uniqueResult();
//
//		if (resultSite == null) {
//			return null;
//		}
//
//		Criterion siteRestriction = Restrictions.eq("site", resultSite);
//
//		Criteria userCriteria = this.session.createCriteria(User.class);
//		userCriteria.add(userExample);
//		userCriteria.add(siteRestriction);
//
//		return (User) userCriteria.uniqueResult();
	}

	@Override
	public User findUserByUsername(String username) {
		List<User> results = findByQuery("SELECT usr.user " +
				"FROM UserSiteRelationship usr " +
				"WHERE usr.site = :site " +
				"AND usr.user.username = :username " +
				"AND usr.user.active = true ",
					new QueryParameter("site",site),
					new QueryParameter("username",username)
				);
		if (results.isEmpty()) {
			return null;
		}
		return results.get(0);
	}
	
	@Override
	public boolean existsUserWithUsername(String username) {
		Object result = countByQuery(
				"SELECT COUNT(*) FROM User as u WHERE u.username = :username",
				new QueryParameter("username", username)
		);
		if ((Long) result > 0) {
			return true;
		}
		return false;
	}

	@Override
	public boolean existsUserWithRut(String rut, List<Integer> notThese) {
		if (notThese == null)
			notThese = Collections.emptyList();
		Object result = countByQuery(
				"SELECT COUNT(*) FROM User as u WHERE u.rut = :rut AND u.id NOT IN (:list)",
				new QueryParameter("rut", rut), 
				new QueryParameter("list", notThese)
		);
		if ((Long) result > 0) {
			return true;
		}
		return false;
	}
	@Override
	public boolean existsUserWithEmail(String email, List<Integer> notThese) {
		if (notThese == null)
			notThese = Collections.emptyList();
		Object result = countByQuery(
				"SELECT COUNT(*) FROM User as u WHERE u.email = :email AND u.id NOT IN (:list)",
				new QueryParameter("email", email), 
				new QueryParameter("list", notThese)
		);
		if ((Long) result > 0) {
			return true;
		}
		return false;
	}

	@Override
	public Site findFirstSiteRelatedWithUser(User user) {
		return (Site) session.createQuery(
				"SELECT usr.site " +
				"FROM UserSiteRelationship usr " +
				"WHERE usr.user = :user").
				setEntity("user", user).
				uniqueResult();
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO#findAllOnSite(cl.k12.core.model.entities.Site)
	 */
	@Override
	public List<User> findAllOnSite(Site site) {
		return findByQuery("SELECT usr.user FROM UserSiteRelationship usr WHERE usr.site = :site", new QueryParameter("site", site));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.model.dao.SitedGenericDAO#retrieveOnSite(java.io.Serializable, cl.k12.core.model.entities.Site)
	 */
	@Override
	public User retrieveOnSite(Integer id, Site site) {
		return (User) session.createQuery("SELECT usr.user FROM UserSiteRelationship usr WHERE usr.site = :site and usr.user.id = :id").
				setEntity("site", site).
				setInteger("id", id).
				uniqueResult();
	}
	
	
}
