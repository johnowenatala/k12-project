/**
 * $Id: LoginManagerImpl.java 2622 2010-12-27 23:09:42Z raul $
 */
package cl.k12.core.services.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.RequestGlobals;
import org.apache.tapestry5.services.Session;
import org.hibernate.HibernateException;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.internal.InactiveUserException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.LoginFailure;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.LoginManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.services.UserSessionStateSource;

/**
 * @author john
 *
 */
public class LoginManagerImpl implements LoginManager {

	private static final int MAX_TRIES = 3;
//	private static final String TRIES_COOKIE = "k12l01";
	/**
	 * Numero de segundos que durara esta cookie.
	 * 21600 = 6H
	 */
	private static final int TRIES_MAX_AGE = 21600;
	
//	private Cookies cookies;
	private RequestGlobals requestGlobals;
	private UserManager userManager;
	private AccessControlManager accessControlManager;
	private SiteLoader siteLoader;
	private UserSessionStateSource userSessionStateSource;
	private Request request;



	private Map<String,Integer> failedTries = new ConcurrentHashMap<String, Integer>();
	private Map<String,Long> forgetTime = new ConcurrentHashMap<String,Long>();
	
	/**
	 * 
	 */
	public LoginManagerImpl(RequestGlobals requestGlobals, 
			UserManager userManager, 
			AccessControlManager accessControlManager,
			SiteLoader siteLoader,
			UserSessionStateSource userSessionStateSource,
			Request request
			) {
		this.requestGlobals = requestGlobals;
		this.userManager = userManager;
		this.accessControlManager = accessControlManager;
		this.siteLoader = siteLoader;
		this.userSessionStateSource = userSessionStateSource;
		this.request = request;
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.impl.LoginManager#login(java.lang.String, java.lang.String)
	 */
	@Override
	public LoginFailure login(String username, String plainPassword) {
		if (username == null || plainPassword == null || username.isEmpty() || plainPassword.isEmpty()) {
			decreaseRemainingTries();
			return LoginFailure.DATA_REQUIRED;
		}
		try {
			boolean login = false;

			User previousUser = userSessionStateSource.getCurrentUser();
			
			String loginUsername = username;
			login = doLogin(loginUsername, plainPassword); 
			//primero probamos login asi no+
			if (!login) {
				//no funco, tal vez su username ahora es con : este sitio
				loginUsername = loginUsername + ":" +  siteLoader.getThisSite().getHostnames()[0];
				login = doLogin(loginUsername, plainPassword); 
			}
			if (!login) {
				accessControlManager.check(CoreAction.LOGIN_FAIL.toAction(), null,username);
				decreaseRemainingTries();
				return LoginFailure.WRONG_DATA;
			}
			if (previousUser != User.ANONYMOUS && previousUser.getId() != userSessionStateSource.getCurrentUser().getId()) {
				clearSession(true);
				return LoginFailure.WAS_LOGUED_IN_BUT_NOW_DOESNT_THANKS_TO_RAUL;
			}
			accessControlManager.check(CoreAction.LOGIN_SUCCESS.toAction(), null,loginUsername);
			//aca fue ok
			clearRemainingTries();
			return null;
		} catch (InactiveUserException e) {
			decreaseRemainingTries();
			return LoginFailure.INACTIVE_USER;
		} catch (DatabaseException e) {
			decreaseRemainingTries();
			return LoginFailure.INTERNAL_ERROR;
		} catch (ActionCheckFailureException e) {
			decreaseRemainingTries();
			return LoginFailure.CHECK_ERROR;
		}
	}
	
	
	/**
	 * Solo se debe usar para hacer login que necesite la aplicacion, NUNCA para
	 * usuarios
	 * 
	 * @param username
	 * @return solo retorna true si pudo loguearse de manera exitosa.
	 */
	@Override
	public boolean privateLogin(String username) {
		User user = null;
		clearSession(false);
		try {
			user = userManager.find(username);
			if (user != null && user.isActive()) {
				userSessionStateSource.getCurrent().setCurrentUser(user);
				return true;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return false;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.impl.LoginManager#loginWithTriesLimit(java.lang.String, java.lang.String)
	 */
	@Override
	public LoginFailure loginWithTriesLimit(String username, String plainPassword) {
		clearCacheTries();
		if (getRemainingTries() <= 0) {
			return LoginFailure.CAPTCHA_REQUIRED;
		}
		return login(username,plainPassword);
	}
	
	@Override
	public int getRemainingTries() {
		String ip = requestGlobals.getHTTPServletRequest().getRemoteAddr();
		return getRemainingTries(ip);
//		String cookieValue = cookies.readCookieValue(TRIES_COOKIE);
//		if (cookieValue == null) {
//			return MAX_TRIES;
//		}
//		try {
//			return Integer.parseInt(cookieValue);
//		} catch (NumberFormatException e) {
//			cookies.writeCookieValue(TRIES_COOKIE, "0",TRIES_MAX_AGE);
//			return 0; 
//		}
	}
	
	@Override
	public void logout() {
		try {
			accessControlManager.check(CoreAction.LOGOUT.toAction(), null);
		} catch (ActionCheckFailureException dontCare) {
		}
		clearSession(true);
		clearCacheTries();
	}

	public void clearRemainingTries() {
		String ip = requestGlobals.getHTTPServletRequest().getRemoteAddr();
		clearRemainingTries(ip);
		clearCacheTries();
//		cookies.removeCookieValue(TRIES_COOKIE);
	}
	
	public void clearCacheTries() {
		long now = System.currentTimeMillis()/1000;
		synchronized (failedTries) {
			for (Map.Entry<String, Long> entry : forgetTime.entrySet()) {
				if (entry.getValue() <= now) {
					clearRemainingTries(entry.getKey());
				}
			}
			if (failedTries.size() != forgetTime.size()) {
				for (String key : failedTries.keySet()) {
					if (!forgetTime.containsKey(key)) {
						failedTries.remove(key);
					}
				}
			}
		}
		
	}
	
	private int getRemainingTries(String ip) {
		synchronized (failedTries) {
			Integer tries = failedTries.get(ip);
			if (tries != null) {
				long expirationTime = forgetTime.get(ip);
				long now = System.currentTimeMillis()/1000;
				if (expirationTime > now) {
					//si aun no ha expirado la restriccion, el conteo sigue siendo valido
					return tries;
				}
				//ya expiro!
				clearRemainingTries(ip);
			}
			return MAX_TRIES;
		}
	}

	private void decreaseRemainingTries() {
			String ip = requestGlobals.getHTTPServletRequest().getRemoteAddr();
			synchronized (failedTries) {
				int remainingTries = getRemainingTries(ip);
				if (remainingTries > 0) {
					remainingTries--;
					failedTries.put(ip, remainingTries);
				}
				forgetTime.put(ip, System.currentTimeMillis()/1000 + TRIES_MAX_AGE);
			}
	//		int remainingTries = getRemainingTries();
	//		if (remainingTries > 0) {
	//			remainingTries--;
	//			cookies.writeCookieValue(TRIES_COOKIE, Integer.toString(remainingTries),TRIES_MAX_AGE);
	//		}
		}

	private void clearRemainingTries(String ip) {
		synchronized (failedTries) {
			failedTries.remove(ip);
			forgetTime.remove(ip);
		}
	}
	
	private boolean doLogin(String username, String plainPassword) throws DatabaseException, InactiveUserException {
		User user = null;
		if ("".equals(username.trim()) || "".equals(plainPassword.trim())) {
			return false;
		}
		try {
			user = userManager.find(username, plainPassword);
			if (user != null) {
				if (user.isActive()) {
		
					userSessionStateSource.getCurrent().setCurrentUser(user);
					return true;
				} else {
					throw new InactiveUserException(user);
				}
			}
			return false;
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
	}
	
	private void clearSession(boolean alsoInvalidate) {
		userSessionStateSource.clearSession();
		if (alsoInvalidate) {
			Session session = request.getSession(false);
			try {
				session.invalidate();
			} catch (Exception dontCare) {
			}
		}
	}
	
}
