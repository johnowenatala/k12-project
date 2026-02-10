package cl.k12.core.exceptions;

import cl.k12.core.model.Action;

public final class ActionCheckFailureException extends AccessNotAllowedException {
	
	private static final long serialVersionUID = -5489228149124651056L;
	
	private Action action;
	
	public ActionCheckFailureException(Action action, String message, Throwable cause) {
		super(message, cause);
		this.action = action;
	}
	
	public ActionCheckFailureException(Action action, String message) {
		super(message);
		this.action = action;
	}

//	public ActionCheckFailureException(String message, Throwable cause) {
//		super(message, cause);
//		this.action = null;
//	}
//
//	public ActionCheckFailureException(String message) {
//		super(message);
//		this.action = null;
//	}

	public Action getAction() {
		return action;
	}
	
}
