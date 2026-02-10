package cl.k12.core.model;

import cl.k12.core.services.LocalizedMessages;

public enum MessageAction {
	CREATE,
	DELETE,
	FORWARD,
	REPLY, 
	MULTIDELETE
	;
	
	public String getLocalizedName(LocalizedMessages local) {
		return local.forClass(ModerationAction.class).get(name());
	}

}
