package cl.k12.core.model.dao;

import java.util.List;
import java.util.Set;

import cl.k12.core.model.entities.Group;

public interface GroupDAO extends SitedGenericDAO<Group, Integer> {

	List<Group> findGroupsStartingWith(String search, int limit, Set<Group> filterList);

	Group findGroupByName(String name);

}
