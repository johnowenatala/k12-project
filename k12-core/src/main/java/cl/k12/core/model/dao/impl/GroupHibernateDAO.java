package cl.k12.core.model.dao.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.GroupDAO;
import cl.k12.core.model.entities.Group;

public final class GroupHibernateDAO extends AbstractHibernateSitedDAO<Group, Integer> implements GroupDAO {

	public GroupHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@SuppressWarnings("unchecked")
	public List<Group> findGroupsStartingWith(String search, int limit, Set<Group> filterList) {
		search = search.replace("\\", "");
		search = search.replace("%", "\\%");
		search = search.replace("_", "\\_");
		
		List<Integer> filterListIds = new ArrayList<Integer>(); 
		for (Group group : filterList) {
			filterListIds.add(group.getId());
		}
		Criteria criteria = session.createCriteria(getPersistentClass()).add(
			Restrictions.and(
				Restrictions.eq("site", this.site), 
				Restrictions.like("name", search+"%")
		));
		if (!filterListIds.isEmpty()) {
			criteria.add(
				Restrictions.not(
					Restrictions.in("id", filterListIds)
				)
			); 
		}
		return (List<Group>) criteria.setMaxResults(limit).list(); 
		
//		findByCriteria(Restrictions.and(
//				Restrictions.eq("site", this.site), 
//				Restrictions.like("name", search+"%")
//				));
	}
	
	public Group findGroupByName(String name) {
		List<Group> groups = findByCriteria(Restrictions.and(
				Restrictions.eq("site", this.site), 
				Restrictions.eq("name", name)
			));
		if (groups.isEmpty()) {
			return null;
		}
		return groups.get(0);
	}
}
