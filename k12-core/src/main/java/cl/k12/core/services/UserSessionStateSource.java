package cl.k12.core.services;

import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.User;

public interface UserSessionStateSource {

	UserSessionState getCurrent();
	
	User getCurrentUser();
	
	void clearSession();
}
