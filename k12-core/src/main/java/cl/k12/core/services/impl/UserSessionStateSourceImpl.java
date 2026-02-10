package cl.k12.core.services.impl;

import org.apache.tapestry5.services.ApplicationStateManager;

import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.UserSessionStateImpl;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserSessionStateSource;

public class UserSessionStateSourceImpl implements UserSessionStateSource {


	private final DAOFactory factory;
	private final SiteLoader siteLoader;
	private final ApplicationStateManager stateManager;
	
	private UserSessionState userSessionState;
	
	public UserSessionStateSourceImpl(DAOFactory factory,
			SiteLoader siteLoader,
			ApplicationStateManager stateManager) {
		this.factory = factory;
		this.siteLoader = siteLoader;
		this.stateManager = stateManager;
	}
	
	
	@Override
	public UserSessionState getCurrent() {
		if (userSessionState == null) {
			userSessionState = load();
		}
		return userSessionState;
	}

	@Override
	public User getCurrentUser() {
		return getCurrent().getCurrentUser();
	}
	
	@Override
	public void clearSession() {
		if (stateManager.exists(UserSessionStateImpl.class)) {
			stateManager.set(UserSessionStateImpl.class, null);
		}
		if (userSessionState != null) {
			if (userSessionState instanceof UserSessionStateImpl) {
				((UserSessionStateImpl)userSessionState).clearSession();
			} else if (userSessionState instanceof UserSessionStateWrapper) {
				((UserSessionStateWrapper)userSessionState).clearSession();
			}
		}
		userSessionState = new UserSessionStateWrapper();
	}


	private UserSessionState load() {
		UserSessionStateImpl sessionStateImpl = stateManager.getIfExists(UserSessionStateImpl.class);
		if (sessionStateImpl == null) {
			return new UserSessionStateWrapper();
		}
		if (!sessionStateImpl.isLoginSite(siteLoader.getThisSite())) {
			return new UserSessionStateWrapper();
		}
		loadCurrentUser(sessionStateImpl);
		return sessionStateImpl;
	}
	
	private void loadCurrentUser(UserSessionStateImpl sessionState) {
		int userId = sessionState.getUserId();
		if (userId == 0) {
			//nada que cargar
			return;
		}
		try {
			User user = factory.getUserDAO().doRetrieve(userId, false);
			if (user.isActive()) {
				sessionState.setCurrentUser(user);
				return;
			}
		} catch (Exception e) {
		}
		//no estaba en bd o bien ya no esta activo
		clearSession();
	}

	private class UserSessionStateWrapper implements UserSessionState {
		private UserSessionStateImpl wrap;
		private boolean onSession = false;
		
		public UserSessionStateWrapper() {
			this(new UserSessionStateImpl());
		}
		public UserSessionStateWrapper(UserSessionStateImpl wrap) {
			wrap.setLoginSite(siteLoader.getThisSite());
			this.wrap = wrap;
			
		}
		
		public boolean isEditMode() {
			return wrap.isEditMode();
		}
		
		public boolean isEditingMenu() {
			return wrap.isEditingMenu();
		}
		
		public User getCurrentUser() {
			return wrap.getCurrentUser();
		}

		public boolean isLoggedIn() {
			return wrap.isLoggedIn();
		}
		
		public void clearSession() {
			if (onSession) {
//				forEdit().clearSession();
//				stateManager.set(UserSessionStateImpl.class, null);
				onSession = false;
			}
			wrap.clearSession();
		}
		
		public void setEditMode(boolean editMode) {
			wrap.setEditMode(editMode);
		}
		
		public void setEditingMenu(boolean editingMenu) {
			wrap.setEditingMenu(editingMenu);
		}
		
		public void setCurrentUser(User currentUser) {
			if (currentUser == null || currentUser == User.ANONYMOUS) {
				wrap.setCurrentUser(currentUser);
			} else {
				forEdit().setCurrentUser(currentUser);
			}
		}
		
		private UserSessionStateImpl forEdit() {
			if (onSession) {
				return wrap;
			}
			stateManager.set(UserSessionStateImpl.class, wrap);
			onSession = true;
			return wrap;
		}
	}
}
