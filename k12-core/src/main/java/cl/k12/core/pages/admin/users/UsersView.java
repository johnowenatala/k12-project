package cl.k12.core.pages.admin.users;

import java.util.Set;

import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.UserRole;
import cl.k12.core.model.UserSiteRelationshipType;
import cl.k12.core.model.entities.Group;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.Login;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;

@Import( library = "UsersList.js" )
public class UsersView {
	
//	@Inject
//	private DAOFactory factory;

	@Inject
	private UserManager manager;
	
	@Property(write=false)
	private User user;
	
	private UserRole userProfile;

	private UserSiteRelationshipType userPrivileges;
	
	@Inject
	private Messages messages;
	
	@SuppressWarnings("unused")
	@Property 
	private Group group;

	@Inject
	private AccessControlManager accessControlManager;
	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@InjectPage
	private ResourceHandlingError errorPage;
	
	@Persist(PersistenceConstants.FLASH)
	private String messageToShow;
	
	Object onActivate(int userId) {
		try {
			//user = factory.getUserDAO().doRetrieve(userId, false);
			user = manager.loadUser(userId);
			accessControlManager.check(CoreAction.VIEW_USER.toAction(), null,user);
			userProfile = manager.getFirstRoleOnFirstSite(user);
			userPrivileges = manager.getPrivileges(user);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}
	
	Object onActivate() {
		if (user == null) {
			try {
				user = manager.getCurrentUser();
				if(user.equals(User.ANONYMOUS)) {
					return Login.class;
				}
				accessControlManager.check(CoreAction.VIEW_USER.toAction(), null,user);
				userProfile = manager.getFirstRoleOnFirstSite(user);
				userPrivileges = manager.getPrivileges(user);
			} catch (Exception e) {
				e.printStackTrace();
				return errorPage.setMessage(e.getLocalizedMessage());
			}
		}
		return EventReturnConstants.CONTINUE;
	}
	
	Integer onPassivate() {
		if(user==null) return null;
		return user.getId();
	}
	
	public Set<Group> getGroups() {
		return user.getGroups();
	}
	
	void afterRender() {
		if(messageToShow != null) {
			javaScriptSupport.addScript("UsersList.updateMessage('%s');", messageToShow);
		}
	}
	
	public boolean getCanListUsers() {
		return accessControlManager.hasAccess(CoreAction.LIST_USERS.toAction(), null);
	}
	
	public boolean isCanModify() {
		if(manager.getCurrentUser().equals(user) && !user.isModifiable()) {
			return false;
		}
		return true;
	}
	
	public String getMessage() {
		return messageToShow;
	}
	
	void setMessageToShow(String message) {
		messageToShow = message;
	}
	
	void setUser(User user) {
		this.user = user;
	}
	
	public String getUserProfile() {
		return messages.get(userProfile.name());
	}
	
	public String getUserPrivileges() {
		return messages.get(userPrivileges == null ? "no-local-privileges" : userPrivileges.name());
	}
	
}
