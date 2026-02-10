package cl.k12.core.exceptions;

import cl.k12.core.model.ResourceVersion;

public class NoSuchVersionException extends UnhandleableException {

	/**
	 * 
	 */
	private static final long serialVersionUID = -4285793817187678160L;
	
	private ResourceVersion version;
	
	public NoSuchVersionException(ResourceVersion version) {
		super("");
		this.version = version;
	}

	public ResourceVersion getVersion() {
		return version;
	}
}
