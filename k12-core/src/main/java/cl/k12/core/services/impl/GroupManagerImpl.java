package cl.k12.core.services.impl;


import java.util.List;
import java.util.Set;

import org.apache.tapestry5.hibernate.HibernateSessionManager;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.model.JoinPolicy;
import cl.k12.core.model.dao.GroupDAO;
import cl.k12.core.model.entities.Group;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.GroupManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;

public class GroupManagerImpl implements GroupManager {
	
	private DAOFactory factory;
	private SiteLoader siteLoader;
	private UserManager userManager;
	
	public GroupManagerImpl(DAOFactory factory, SiteLoader siteLoader,UserManager userManager,HibernateSessionManager hsm) {
		this.factory = factory;
		this.siteLoader = siteLoader;
		this.userManager = userManager;
//		this.hsm = hsm;
	}
	
	public List<Group> listGroups() {
		return getDAO().findAllOnThisSite();
	}
	
	public List<Group> findGroupsStartingWith(String search, int limit, Set<Group> filterList) {
		return getDAO().findGroupsStartingWith(search, limit, filterList);
	}
	
	public Group findGroup(String name) {
		return getDAO().findGroupByName(name);
	}
	
	public Group createNewGroup() {
		Group newGroup = new Group();
		newGroup.setSite(siteLoader.getThisSite());
		newGroup.setJoinPolicy(JoinPolicy.CONTROLLED);
		newGroup.getOwnerUsers().add(userManager.getCurrentUser());
		return newGroup;
	}
	
	public Group loadGroup(int groupId) {
		try {
			return getDAO().doRetrieve(groupId, false);
		} catch (Exception e) {
			return null;
		}
	}
	
	public Group saveGroup(Group group) throws DatabaseException {
		try {
			Group saved = getDAO().doSave(group);
			factory.commit();
			return saved;
		} catch (Exception e) {
			throw new DatabaseException(e);
		}
	}

	private GroupDAO getDAO() {
		return factory.getGroupDAO();
	}

//	private HibernateSessionManager hsm;
	
	public void deleteGroup(Group group) throws DatabaseException {
//		try {
//			System.out.println(hsm);
//			org.hibernate.Session session = hsm.getSession();
//			System.out.println(session);
//			org.hibernate.Query a = session.createQuery("delete from ResourcePermission p where p.groupAccessLevel[ :group ] != null");
//			a.setEntity("group", group);
//			a.executeUpdate();
//			session.flush();
//			getDAO().doDelete(group);
//		} catch (Exception e) {
//			throw new DatabaseException(e);
//		}
	}

	public void deleteGroup(int groupId) throws DatabaseException {
//		try {
//			deleteGroup(loadGroup(groupId));
////			getDAO().doDelete(groupId);
//		} catch (Exception e) {
//			throw new DatabaseException(e);
//		}
	}

	public void rename(int groupId, String newName) throws DatabaseException {
		try {
			loadGroup(groupId).setName(newName);
		} catch (Exception e) {
			throw new DatabaseException(e);
		}
	}
}
