package cl.k12.core.services.impl;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.hibernate.HibernateException;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.internal.InactiveUserException;
import cl.k12.core.model.GenericProfileType;
import cl.k12.core.model.UserRole;
import cl.k12.core.model.UserSiteRelationshipType;
import cl.k12.core.model.dao.ProfileDAO;
import cl.k12.core.model.dao.UserDAO;
import cl.k12.core.model.dao.UserSiteRelationshipDAO;
import cl.k12.core.model.dao.impl.UserSiteRelationshipHibernateDAO;
import cl.k12.core.model.entities.GenericProfile;
import cl.k12.core.model.entities.MainSite;
import cl.k12.core.model.entities.Parent;
import cl.k12.core.model.entities.Profile;
import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Student;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.Teacher;
import cl.k12.core.model.entities.User;
import cl.k12.core.model.entities.UserSiteRelationship;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.services.UserSessionStateSource;
import cl.k12.core.util.SafeCast;

public final class UserManagerImpl implements UserManager {

	private DAOFactory factory;
	private UserSessionStateSource userSessionStateSource;
	private SiteLoader siteLoader;

	public UserManagerImpl(DAOFactory factory, UserSessionStateSource userSessionStateSource,
			SiteLoader siteLoader) {
		this.factory = factory;
		this.userSessionStateSource = userSessionStateSource;
		this.siteLoader = siteLoader;
	}

	// TODO: cuando el usuario se logee, eventualmente habra que cargar la
	// localizacion en la sesion (desde la config)
	// Hint: org.apache.tapestry.services.PersistentLocale
	// TODO: Al loguearse si no hay locale configurado para el usuario (o sitio)
	// se utilizara el del request o el por defecto (y se ingresa en BD)
	public User find(String username, String plainPassword) throws DatabaseException, InactiveUserException {
		User user = null;
		try {
			user = getDAO().find(username, plainPassword);
			if (user != null && !user.isActive()) {
				throw new InactiveUserException(user);
			}
			return user;
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
	}

	public User find(String username) throws DatabaseException {
		User user = null;
		try {
			user = getDAO().find(username);
			if (user != null && user.isActive()) {
				return user;
			}
			return null;
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
	}
	
	@Override
	public User findByEmail(String email) throws DatabaseException {
		User user = null;
		try {
			user = getDAO().findByEmail(email);
			if (user != null && user.isActive()) {
				return user;
			}
			return null;
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
	}

	public User getCurrentUser() {
		return userSessionStateSource.getCurrentUser();
	}

	protected Site getCurrentSite() {
		return siteLoader.getThisSite();
	}

	public List<User> listUsers() {
		return getDAO().findAllOnThisSite();
	}

	public List<User> findUsersStartingWith(String search, int limit, Set<User> filterList) {
		return getDAO().findUsersStartingWith(search, limit, filterList);
	}

	@Override
	public List<User> findAccessibleUsersFromThisSite(String search, int limit) {
		return getDAO().findAccesibleUsersStartingWith(getCurrentUser(),search, limit);
	}

	public User findUser(String username) {
		return getDAO().findUserByUsername(username);
	}

	@Override
	public User findUserFromAnySite(String username, String sitehostname) {
		return getDAO().findByUsernameFromAnySite(username, sitehostname);
	}

	// private UserSessionState getSession() {
	// // UserSessionState sessionState =
	// stateManager.getIfExists(UserSessionState.class);
	// // if (sessionState == null) {
	// // sessionState = new UserSessionState();
	// // stateManager.set(UserSessionState.class, sessionState);
	// // }
	// // return sessionState;
	// return userSessionStateSource.getCurrent();
	// }

	public User createNewUser() {
		User newUser = new User();
		newUser.getProfiles().add(
				new UserSiteRelationship(newUser, getCurrentSite(), UserSiteRelationshipType.ACCEPTED));
		// newUser.setSite(getCurrentSite());
		return newUser;
	}

	public User loadUser(int userId) {
		try {
			return getDAO().doRetrieve(userId, false);
		} catch (Exception e) {
			return null;
		}
	}

	public User saveUser(User user) throws DatabaseException {
		try {
			User saved = getDAO().doSave(user);
			factory.commit();
			return saved;
		} catch (Exception e) {
			throw new DatabaseException(e);
		}
	}

	@Override
	public Site getSite(User user) {
		return getDAO().findFirstSiteRelatedWithUser(user);
	}

	private UserDAO getDAO() {
		return factory.getUserDAO();
	}

	private UserSiteRelationshipDAO getUserSiteRelationshipDAO() {
		return factory.getGenericDAO(UserSiteRelationshipHibernateDAO.class);
	}

	@Override
	public boolean isAdmin() {
		return isAdmin(getCurrentUser());
	}

	@Override
	public boolean isModerator() {
		return isModerator(getCurrentUser());
	}

	@Override
	public boolean isModerated() {
		return isModerated(getCurrentUser());
	}

	@Override
	public boolean isRegularUser() {
		return isRegularUser(getCurrentUser());
	}

	public boolean isAdmin(User user) {
		return getBestPrivileges(user) == UserSiteRelationshipType.ADMINISTRATOR;
		// return user != null && user != User.ANONYMOUS && (//que el usuario
		// sea al menos normal y ...
		// config.getAdminGroup().getUsers().contains(user) || (// o bien es un
		// administrador local
		// user.getSite() != null &&
		// !config.getSite().equals(user.getSite()) && // o es un usuario
		// externo,
		// isAncestorSite(user.getSite()) && //de un sitio de confianza
		// user.getSite().getAdminGroup().getUsers().contains(user) //donde si
		// es administrador
		// )
		// );
	}

	public boolean isModerator(User user) {
		UserSiteRelationshipType userSiteRelationshipType = getBestPrivileges(user);
		return userSiteRelationshipType == UserSiteRelationshipType.ADMINISTRATOR || // es
																						// un
																						// admin
				userSiteRelationshipType == UserSiteRelationshipType.MODERATOR; // o
																				// un
																				// moderador
		// return user != null && user != User.ANONYMOUS && (//que el usuario
		// sea al menos normal y ...
		// config.getModeratorGroup().getUsers().contains(user) || (// o bien es
		// un moderador local
		// user.getSite() != null &&
		// !config.getSite().equals(user.getSite()) && // o es un usuario
		// externo,
		// isAncestorSite(user.getSite()) && //de un sitio de confianza
		// user.getSite().getModeratorGroup().getUsers().contains(user) //donde
		// si es moderador
		// )
		// );
	}

	public boolean isModerated(User user) {
		return getBestPrivileges(user) == UserSiteRelationshipType.MODERATED;
		// return config.getModeratedGroup().getUsers().contains(user) || (// es
		// moderado si esta moderado localmente o
		// user.getSite() != null &&
		// user.getSite().getModeratedGroup().getUsers().contains(user) // si
		// esta moderado en su sitio de origen (me da = cual sea.
		// );
		// aca no verifico que sea de un sitio amigo, porque si es externo, o
		// bien es de un sitio amigo o bien se logueo hackeando
		// el sistema. Si es el caso, que pena, pero si estas moderado, igual te
		// lo consederamos :P . Y la confianza, no importa en moderar.
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#isRegularUser(cl.k12.core.model.entities
	 * .User)
	 */
	@Override
	public boolean isRegularUser(User user) {
		UserSiteRelationshipType userSiteRelationshipType = getBestPrivileges(user);
		return userSiteRelationshipType == UserSiteRelationshipType.ADMINISTRATOR || // es
																						// un
																						// admin
				userSiteRelationshipType == UserSiteRelationshipType.MODERATOR
				|| // o un moderador
				userSiteRelationshipType == UserSiteRelationshipType.ACCEPTED
				|| // o un usuario regular
				userSiteRelationshipType == UserSiteRelationshipType.MODERATED;
	}
	
	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#isDependantWorker(cl.k12.core.model.
	 * entities.User)
	 */
	@Override
	public boolean isDependantWorker(User user) {
		return isDependantWorker(user, siteLoader.getThisSite());
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#isDependantWorker(cl.k12.core.model.
	 * entities.User, cl.k12.core.model.entities.Site)
	 */
	@Override
	public boolean isDependantWorker(User user, Site site) {
		Supporter supporter = null;
		if (SafeCast.is(site, Supporter.class)) {
			supporter = SafeCast.cast(site);
		} else if (SafeCast.is(site, School.class)) {
			supporter = SafeCast.cast(site, School.class).getSupporter();
			if(supporter == null) {
				return false;
			}
		} else {
			return false;
		}

		List<UserSiteRelationship> userSiteRelationships = getUserSiteRelationshipDAO().getIndirectRelationships(user,
				supporter);

		if (userSiteRelationships == null || userSiteRelationships.size() == 0) {
			return false;
		}

		for (UserSiteRelationship userSiteRelationship : userSiteRelationships) {
			List<Profile> profiles = userSiteRelationship.getProfiles();
			for (Profile profile : profiles) {
				if (SafeCast.is(profile, Teacher.class)) {
					return true;
				}
				if (SafeCast.is(profile, GenericProfile.class)) {
					switch (SafeCast.cast(profile,GenericProfile.class).getType()) {
					case ASSISTANT_PRINCIPAL:
					case CLEANING_PERSONNEL:
					case CLERK:
					case DIRECTOR_OF_STUDIES:
					case INSPECTOR:
					case LIBRARIAN:
					case PRINCIPAL:
					case SUPPORTER:
						return true;
					default:
						return false;
					}
				}
			}
		}

		return false;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.UserManager#existsUsername(java.lang.String)
	 */
	@Override
	public boolean existsUsername(String username) {
		return getDAO().existsUserWithUsername(username);
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.UserManager#existsEmail(java.lang.String, cl.k12.core.model.entities.User)
	 */
	@Override
	public boolean existsEmail(String email, User ignoreUser) {
		return getDAO().existsUserWithEmail(email,asIdList(ignoreUser));
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.UserManager#existsRut(java.lang.String, cl.k12.core.model.entities.User)
	 */
	@Override
	public boolean existsRut(String rut, User ignoreUser) {
		return getDAO().existsUserWithRut(rut,asIdList(ignoreUser));
	}
	
	private List<Integer> asIdList(User user) {
		return user == null ? null : Arrays.asList(Integer.valueOf(user.getId()));
	}
	
	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.core.services.UserManager#getPrivilege()
	 */
	@Override
	public UserSiteRelationshipType getPrivileges() {
		return getPrivileges(getCurrentUser());
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#getPrivilege(cl.k12.core.model.entities
	 * .User)
	 */
	@Override
	public UserSiteRelationshipType getPrivileges(User user) {
		UserSiteRelationship usr = getLocalUserSiteRelationship(user, getCurrentSite());
		return usr == null ? null : usr.getType();
	}

	/**
	 * Entrega la USR entre el usuario y el sitio dado
	 * 
	 * @param user
	 * @param site
	 * @return
	 */
	protected UserSiteRelationship getLocalUserSiteRelationship(User user, Site site) {
		if (user == null || user == User.ANONYMOUS || site == null) {
			return null;
		}
		return getUserSiteRelationshipDAO().getUserSiteRelationshipFor(user, site);
	}

	private UserSiteRelationshipType getBestPrivileges(User user) {
		UserSiteRelationship usr = findBestUserSiteRelationship(user);
		return usr == null ? null : usr.getType();
	}

	/**
	 * Si este sitio es un MainSite, simplemente entrega la UserSiteRelationship
	 * (USR) con este sitio. Si este sitio es un Supporter, entrega el USR con
	 * mayor privilegios entre la USR con este sitio y con k12. Si este es un
	 * School, entrega el USR con mayor privilegios entre la USR con este sitio,
	 * su Supporter (de haber) y k12
	 * 
	 * @param user
	 * @return
	 */
	private UserSiteRelationship findBestUserSiteRelationship(User user) {
		Site localSite = getCurrentSite();
		if (SafeCast.is(localSite, MainSite.class)) {
			return getLocalUserSiteRelationship(user, localSite);
		}
		Site mainSite = factory.getSiteDAO().findMainSite();
		if (SafeCast.is(localSite, Supporter.class)) {
			return betterPrivileges(getLocalUserSiteRelationship(user, localSite), getLocalUserSiteRelationship(user,
					mainSite));
		}
		if (SafeCast.is(localSite, School.class)) {
			School school = SafeCast.cast(localSite);
			return betterPrivileges(getLocalUserSiteRelationship(user, localSite), betterPrivileges(
					getLocalUserSiteRelationship(user, school.getSupporter()),
					getLocalUserSiteRelationship(user, mainSite)));
		}
		throw new RuntimeException("Unknown class " + localSite.getClass().getName() + " for local site " + localSite);
	}

	/**
	 * Elije el UserSiteRelationship con mayores privilegios. Ante igualdad de
	 * condiciones, entrega el primer argumento.
	 * 
	 * @param usr1
	 * @param usr2
	 * @return
	 */
	private static UserSiteRelationship betterPrivileges(UserSiteRelationship usr1, UserSiteRelationship usr2) {
		if (usr1 == usr2 || usr2 == null || usr2.getType() == null) {
			return usr1;
		}
		if (usr1 == null || usr1.getType() == null) {
			return usr2;
		}

		switch (usr1.getType()) {
		case ADMINISTRATOR:
			return usr1;
		case MODERATOR:
			switch (usr2.getType()) {
			case ADMINISTRATOR:
				return usr2;
			}
			return usr1;
		case ACCEPTED:
			switch (usr2.getType()) {
			case ADMINISTRATOR:
			case MODERATOR:
				return usr2;
			}
			return usr1;
		case MODERATED:
			switch (usr2.getType()) {
			case ADMINISTRATOR:
			case MODERATOR:
			case ACCEPTED:
				return usr2;
			}
			return usr1;
		case NONE:
			switch (usr2.getType()) {
			case ADMINISTRATOR:
			case MODERATOR:
			case ACCEPTED:
			case MODERATED:
				return usr2;
			}
			return usr1;
		}
		throw new RuntimeException("Cannot decide between UserSiteRelationships "
				+ usr1.getId()
				+ " and "
				+ usr2.getId()
				+ ": unknown type "
				+ usr1.getType());
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#relate(cl.k12.core.model.entities.User,
	 * cl.k12.core.model.UserSiteRelationshipType)
	 */
	@Override
	public void relate(User user, UserSiteRelationshipType privilege) {
		relate(user, getCurrentSite(), privilege);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#relate(cl.k12.core.model.entities.User,
	 * cl.k12.core.model.entities.Site,
	 * cl.k12.core.model.UserSiteRelationshipType)
	 */
	@Override
	public void relate(User user, Site site, UserSiteRelationshipType privilege) {
		UserSiteRelationshipDAO dao = getUserSiteRelationshipDAO();
		UserSiteRelationship usr = dao.getUserSiteRelationshipFor(user, site);
		if (usr == null) {
			// tal vez estabamos creando el usuario
			usr = getRelationshipForFirstSite(user);
			// nop, no hay
			if (usr == null) {
				usr = new UserSiteRelationship();
				usr.setUser(user);
				usr.setSite(site);
			}
		}
		usr.setType(privilege);
		dao.doSave(usr);
		factory.commit();
		return;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#getFirstRoleOnFirstSite(cl.k12.core.
	 * model.entities.User)
	 */
	@Override
	@Deprecated
	public UserRole getFirstRoleOnFirstSite(User user) {
		if (user == null) {
			throw new IllegalArgumentException("user no puede ser nulo");
		}
		UserSiteRelationship siteRelationship = getRelationshipForFirstSite(user);
		if (siteRelationship != null) {
			Profile profile = null;
			if (siteRelationship.getProfiles() != null && !siteRelationship.getProfiles().isEmpty()) {
				profile = siteRelationship.getProfiles().get(0);
			}
			return profileToUserRole(profile);
		}
		return null;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.UserManager#setFirstRoleOnFirstSite(cl.k12.core.
	 * model.entities.User, cl.k12.core.model.UserRole)
	 */
	@Override
	@Deprecated
	public void setFirstRoleOnFirstSite(User user, UserRole role) {
		if (user == null) {
			throw new IllegalArgumentException("user no puede ser nulo");
		}
		if (role == null) {
			throw new IllegalArgumentException("el rol no puede ser vacío");
		}
		UserSiteRelationship siteRelationship = getRelationshipForFirstSite(user);
		if (siteRelationship == null) {
			throw new IllegalStateException("Lo sentimos, pero su usuario no posee ningún sitio asociado.");
		}
		UserRole currentRole = null;
		Profile currentProfile = null;
		if (siteRelationship != null
				&& siteRelationship.getProfiles() != null
				&& !siteRelationship.getProfiles().isEmpty()) {
			currentProfile = siteRelationship.getProfiles().get(0);
			currentRole = profileToUserRole(currentProfile);
		}
		if (currentRole == role) {
			return;
		}
		// hay que cambiar el profile
		/*
		 * 4 casos: * cambio entre Teacher (master true/false) * cambio entre
		 * GenericProfile * cambio entre profiles distintos
		 */
		ProfileDAO dao = factory.getProfileDAO();
		Profile newProfile = roleToNewProfile(role);
		// entre teacher
		if ((currentRole == UserRole.PROFESOR_JEFE || currentRole == UserRole.PROFESOR_DE_ASIGNATURA)
				&& (role == UserRole.PROFESOR_JEFE || role == UserRole.PROFESOR_DE_ASIGNATURA)) {
			Teacher teacherProfile = SafeCast.cast(currentProfile);
			teacherProfile.setMaster(role == UserRole.PROFESOR_JEFE);
			dao.doSave(teacherProfile);
			// entre generic profile
		} else if (newProfile != null
				&& SafeCast.is(newProfile, GenericProfile.class)
				&& currentProfile != null
				&& SafeCast.is(currentProfile, GenericProfile.class)) {
			GenericProfile genericCurrentProfile = SafeCast.cast(currentProfile);
			GenericProfile genericNewProfile = SafeCast.cast(newProfile);
			genericCurrentProfile.setType(genericNewProfile.getType());
			dao.doSave(genericCurrentProfile);
		} else {
			// es un cambio total. primero, eliminemos el actual profile:
			if (currentProfile != null) {
				siteRelationship.getProfiles().remove(currentProfile);
				dao.doDelete(currentProfile);
			}
			// ahora, creamos el que corresponda
			if (newProfile != null) {
				newProfile.setUserSiteRelationship(siteRelationship);
				siteRelationship.getProfiles().add(newProfile);
				// save profile
				dao.doSave(newProfile);
			}
		}
		factory.commit();
	}

	private UserSiteRelationship getRelationshipForFirstSite(User user) {
		List<UserSiteRelationship> profiles = user.getProfiles();
		if (profiles != null && !profiles.isEmpty()) {
			return profiles.get(0);
		}
		return null;
	}

	@Deprecated
	private UserRole profileToUserRole(Profile p) {
		if (SafeCast.is(p, Teacher.class)) {
			return SafeCast.cast(p, Teacher.class).isMaster() ? UserRole.PROFESOR_JEFE : UserRole.PROFESOR_DE_ASIGNATURA;
		}
		if (SafeCast.is(p, Parent.class)) {
			return UserRole.APODERADO;
		}
		if (SafeCast.is(p, Student.class)) {
			return UserRole.ALUMNO;
		}
		if (SafeCast.is(p, GenericProfile.class)) {
			GenericProfileType type = SafeCast.cast(p, GenericProfile.class).getType();
			switch (type) {
			case SUPPORTER:
				return UserRole.SOSTENEDOR;
			case PRINCIPAL:
				return UserRole.DIRECTOR;
			case ASSISTANT_PRINCIPAL:
				return UserRole.SUB_DIRECTOR;
			case DIRECTOR_OF_STUDIES:
				return UserRole.JEFE_DE_UTP;
			case INSPECTOR:
				return UserRole.INSPECTOR;
			case LIBRARIAN:
				return UserRole.BIBLIOTECARIO;
			case CLERK:
				return UserRole.ADMINISTRATIVO;
			case CLEANING_PERSONNEL:
				return UserRole.AUXILIAR_DE_ASEO;
			}
		}
		return UserRole.OTRO;
	}

	@Deprecated
	private Profile roleToNewProfile(UserRole role) {
		if (role == null) {
			return null;
		}
		switch (role) {
		case PROFESOR_JEFE:
			Teacher t = new Teacher();
			t.setMaster(true);
			return t;
		case PROFESOR_DE_ASIGNATURA:
			t = new Teacher();
			t.setMaster(false);
			return t;
		case APODERADO:
			return new Parent();
		case ALUMNO:
			return new Student();
		case OTRO:
			return null;
		default:
			GenericProfile p = new GenericProfile();
			switch (role) {
			case SOSTENEDOR:
				p.setType(GenericProfileType.SUPPORTER);
				break;
			case DIRECTOR:
				p.setType(GenericProfileType.PRINCIPAL);
				break;
			case SUB_DIRECTOR:
				p.setType(GenericProfileType.ASSISTANT_PRINCIPAL);
				break;
			case JEFE_DE_UTP:
				p.setType(GenericProfileType.DIRECTOR_OF_STUDIES);
				break;
			case INSPECTOR:
				p.setType(GenericProfileType.INSPECTOR);
				break;
			case BIBLIOTECARIO:
				p.setType(GenericProfileType.LIBRARIAN);
				break;
			case ADMINISTRATIVO:
				p.setType(GenericProfileType.CLERK);
				break;
			case AUXILIAR_DE_ASEO:
				p.setType(GenericProfileType.CLEANING_PERSONNEL);
				break;
			default:
				throw new IllegalArgumentException("unknown profile and cannot be converted!");
			}
			return p;
		}
	}
}
