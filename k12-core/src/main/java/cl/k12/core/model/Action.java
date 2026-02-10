package cl.k12.core.model;

import cl.k12.core.services.LocalizedMessages;

/**
 * @author John Owen
 *
 */
public class Action {
	
	private final String name;
	
	private final AccessLevel requiredAccessLevel;
	
	private final boolean registerOnSuccess;
	private final boolean registerOnFailure;
	
	public Action(String name, AccessLevel requiredAccessLevel) {
		this(name,requiredAccessLevel,true,false);
	}
	public Action(String name, AccessLevel requiredAccessLevel,boolean registerOnSuccess) {
		this(name,requiredAccessLevel,registerOnSuccess,!registerOnSuccess);
	}
	
	public Action(String name, AccessLevel requiredAccessLevel,boolean registerOnSuccess,boolean registerOnFailure) {
		this.name = name;
		this.requiredAccessLevel = requiredAccessLevel;
		this.registerOnSuccess = registerOnSuccess;
		this.registerOnFailure = registerOnFailure;
	}
	
	public final String getName() {
		return name;
	}
	
	public String getLocalizedName(LocalizedMessages local) {
		return getName();
	}
	
	public final AccessLevel getRequiredAccessLevel() {
		return requiredAccessLevel;
	}
	
	public final boolean registerOnSuccess() {
		return registerOnSuccess;
	}
	public final boolean registerOnFailure() {
		return registerOnFailure;
	}
	
	@Override
	public final boolean equals(Object obj) {
		return obj != null && 
			obj instanceof Action && 
			( getName() == null ? ((Action)obj).getName() == null : getName().equals(((Action)obj).getName()) );
	}
	@Override
	public final int hashCode() {
		return Action.class.hashCode() * (getName() == null ? 1 : getName().hashCode());
	}
}
