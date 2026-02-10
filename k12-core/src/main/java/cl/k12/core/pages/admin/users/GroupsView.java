package cl.k12.core.pages.admin.users;

import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.Group;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.GroupManager;
import cl.k12.core.util.EventReturnConstants;

public class GroupsView {
		
	@Property
	private Group group;

	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	
	@Inject
	private GroupManager manager;
	
	Object onActivate() {
		return GroupsList.class;
	}
	Object onActivate(int groupId) {
		try {
			//user = factory.getUserDAO().doRetrieve(userId, false);
			group = manager.loadGroup(groupId);
			accessControlManager.check(CoreAction.VIEW_GROUP.toAction(), null);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}
	
	Integer onPassivate() {
		if(group==null) return null;
		return group.getId();
	}
	
	public boolean getGroupHasUsers() {
		return (group.getUsers().size()  > 0);
	}
}
