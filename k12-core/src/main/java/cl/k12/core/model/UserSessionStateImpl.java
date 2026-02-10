package cl.k12.core.model;

import java.io.Serializable;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.User;

public class UserSessionStateImpl implements UserSessionState, Serializable {

	private static final long serialVersionUID = 4959494172971311490L;

	private boolean editMode;
	
	private boolean editingMenu;
	
	private transient User currentUser = null;
	private int userId;
	
	private int loginSiteId;
	
	public UserSessionStateImpl() {
		clearSession();
	}
	
	public void setEditMode(boolean editMode) {
		this.editMode = editMode;
	}
	
	public boolean isEditMode() {
		return editMode;
	}
	
	public boolean isEditingMenu() {
		return editMode && editingMenu;
	}
	
	public void setEditingMenu(boolean editingMenu) {
		this.editingMenu = editingMenu;
	}
	
	public void clearSession() {
		editMode = false;
		editingMenu = false;
		currentUser = null;
		userId = 0;
		loginSiteId = 0;
	}
	
	public void setCurrentUser(User newCurrentUser) {
		if (newCurrentUser == User.ANONYMOUS || newCurrentUser == null) {
			userId = 0;
			currentUser = null;
		} else {
			userId = newCurrentUser.getId();
			currentUser = newCurrentUser;
		}
	}
	
	public User getCurrentUser() {
		if (currentUser == null) {
			return User.ANONYMOUS;
		}
		return currentUser;
	}
	
	/**
	 * @return the userId
	 */
	public int getUserId() {
		return userId;
	}
	
	public boolean isLoggedIn() {
		return getCurrentUser() != User.ANONYMOUS;
	}

	public void setLoginSite(Site site) {
		loginSiteId = (site != null) ? site.getId() : 0;
	}
	
	public boolean isLoginSite(Site site) {
		return site != null && site.getId() == loginSiteId;
	}
}
