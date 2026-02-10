package cl.k12.core.model;

import cl.k12.core.model.entities.Resource;


public final class ResourceEditInfo {

	/**
	 * El usuario actual puede publicar?
	 */
    private boolean publish;

    /**
     * El usuario actual puede moderar este recurso?
     */
    private boolean moderator;

    /**
     * Existe una version LAST de este recurso?
     */
    private boolean lastVersion;

    /**
     * Existe una version publicada? (CURRENT)
     */
    private boolean currentVersion;

    /**
     * Recurso
     */
    private Resource resource;
    
    

    public ResourceEditInfo(Resource resource, boolean currentVersion,
			boolean lastVersion, boolean publish, boolean moderator) {
		this.resource = resource;
		this.currentVersion = currentVersion;
		this.lastVersion = lastVersion;
		this.publish = publish;
		this.moderator = moderator;
	}

	public boolean hasCurrentVersion () {
        return currentVersion;
    }

    public boolean hasLastVersion () {
        return lastVersion;
    }

    public boolean isModerator () {
        return moderator;
    }

    public boolean canPublish () {
        return publish;
    }

    public Resource getResource () {
        return resource;
    }
}

