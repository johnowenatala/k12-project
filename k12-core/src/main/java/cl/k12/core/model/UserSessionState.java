package cl.k12.core.model;

import cl.k12.core.model.entities.User;

public interface UserSessionState {
	
	/**
	 * Setea el modo de edición. Este método no crea una nueva sesión.
	 * @param editMode
	 */
	public void setEditMode(boolean editMode);
	
	public boolean isEditMode();
	
	public boolean isEditingMenu();
	
	/**
	 * Setea el modo de edición. Este método no crea una nueva sesión.
	 * @param editingMenu
	 */
	public void setEditingMenu(boolean editingMenu);
	
	public void setCurrentUser(User currentUser);
	
	public User getCurrentUser();
	
	public boolean isLoggedIn();
	
}
