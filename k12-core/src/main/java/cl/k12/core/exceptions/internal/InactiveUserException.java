package cl.k12.core.exceptions.internal;

import cl.k12.core.exceptions.K12SecurityException;
import cl.k12.core.model.entities.User;

public class InactiveUserException extends K12SecurityException {

	private static final long serialVersionUID = -7992047273927419549L;
	
	private User inactiveUser;
	
	public InactiveUserException(User user) {
		super();
		this.inactiveUser = user;
	}

	public User getInactiveUser() {
		return inactiveUser;
	}

}
