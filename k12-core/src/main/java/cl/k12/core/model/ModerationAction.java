package cl.k12.core.model;

import cl.k12.core.services.LocalizedMessages;

public enum ModerationAction {
	REQUIRE_PUBLISH,
	CANCEL_REQUIREMENT,
	REJECT_PUBLISH,
	COMMENT,
	PUBLISH,
	;
	
	public String getLocalizedName(LocalizedMessages local) {
		return local.forClass(ModerationAction.class).get(name());
	}
}