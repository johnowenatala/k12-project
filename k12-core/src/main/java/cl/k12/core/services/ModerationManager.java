package cl.k12.core.services;

import java.util.List;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.model.Moderable;
import cl.k12.core.model.ModerationAction;
import cl.k12.core.model.entities.ModerationInfo;
import cl.k12.core.model.entities.Resource;

public interface ModerationManager {
	
	public void doAction(ModerationAction action, Resource resource, String cause) throws UnhandleableException, DatabaseException;
	
	public ModerationInfo findModerationInfo(Resource resource);
	
	public ModerationInfo createModerationInfo(Resource forResource);
	
	
	public void doAction(ModerationAction action, Moderable moderable, String cause);
	
	public ModerationInfo findModerationInfo(Moderable moderable);
	
	public ModerationInfo createModerationInfo(Moderable moderable);
	
	public List<ModerationInfo> listModerables();
		
	public static enum ModerableType {
		RESOURCE,
		MODERABLE,
	}
}
