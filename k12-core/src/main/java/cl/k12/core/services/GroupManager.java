package cl.k12.core.services;

import java.util.List;
import java.util.Set;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.model.entities.Group;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.User;

public interface GroupManager {

	
	/**
	 * Crea una instancia nueva de {@link User} sin información salvo por el {@link Site} asociado.
	 * @return la nueva instancia de {@link User}
	 */
	public Group createNewGroup();
	
	public Group loadGroup(int groupId);
	
	public Group saveGroup(Group group) throws DatabaseException;
	
	public void deleteGroup(Group group) throws DatabaseException;
	
	public void deleteGroup(int groupId) throws DatabaseException;
	
	public List<Group> listGroups();
	
	public List<Group> findGroupsStartingWith(String search, int limit, Set<Group> filterList);
	
	public Group findGroup(String name);

	public void rename(int groupId, String newName) throws DatabaseException;
	
}
