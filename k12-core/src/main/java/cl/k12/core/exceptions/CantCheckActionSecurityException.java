package cl.k12.core.exceptions;

import cl.k12.core.model.Action;

public class CantCheckActionSecurityException extends K12SecurityException {

	private static final long serialVersionUID = -3629831149163874998L;
	
	private final Action action;
	
	public CantCheckActionSecurityException(Action action) {
		super("Cant handle action "+action);
		this.action = action;
	}

	public CantCheckActionSecurityException(Action action, Throwable cause) {
		super("Cant handle action "+action,cause);
		this.action = action;
	}

	public Action getAction() {
		return action;
	}
	
}
