package cl.k12.core.pages.admin.users;

import java.util.List;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.UserSiteRelationshipType;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;

@Import( library = {"UsersList.js","../../../js/RolloverMenu.js"} )
public class UsersList {

	@Inject
	private UserManager userManager;
	
	@Inject
	private Messages messages;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Property
	private User currentUser;
	
	private List<User> users = null;
	private List<UserSiteRelationshipType> privileges = null;
	
	@Property
	private String usersContainerId = "userListing";

	@Persist(PersistenceConstants.FLASH)
	private String messageToShow;

	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	
	Object onActivate() {
		try {
			accessControlManager.check(CoreAction.LIST_USERS.toAction(), null);
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.CONTINUE;
	}
	
	void afterRender() {
		javaScriptSupport.addScript("UsersList.createNewUserURL = '%s';", pageRenderLinkSource.createPageRenderLink(UsersEdit.class));
		javaScriptSupport.addScript("UsersList.editUserURL = '%s';", pageRenderLinkSource.createPageRenderLinkWithContext(UsersEdit.class, "_CONTEXT_"));
		javaScriptSupport.addScript("UsersList.listGroupsURL = '%s';", pageRenderLinkSource.createPageRenderLink(GroupsList.class));
		if(messageToShow != null) {
			javaScriptSupport.addScript("UsersList.updateMessage('%s');", messageToShow);
		}
		javaScriptSupport.addScript("new RolloverMenuContainer('%s', '%s', '%s')", usersContainerId, "a.user_change", "div.userDialog");
//		support.addScript("$('%s').delegators('click', {" +
//				"'a.user_change': UsersList.showUserBubble," +
//				"'div.userDialog': UsersList.hideUserBubbleFromBubble" +
//				"});",usersContainerId);
//		support.addScript("$('%s').delegators('mouseout', {" +
//				"'a.user_change': UsersList.startUserBubbleCloseTimer," +
//				"'div.userDialog': UsersList.startUserBubbleCloseTimerFromBubble" +
//				"});",usersContainerId);
//		support.addScript("$('%s').delegators('mouseover', {" +
//				"'a.user_change': UsersList.cancelUserBubbleCloseTimer," +
//				"'div.userDialog': UsersList.cancelUserBubbleCloseTimerFromBubble" +
//				"});",usersContainerId);
	}
	
	
	public List<User> getUsers() {
		if (users == null) {
			users = userManager.listUsers();
		}
		return users;
	}
	
	
	public String getUserPrivileges() {
		/*
		 * Aunque en este metodo podria obtenerse directamente el
		 * UserSiteRelationshipType para cada usuario,
		 * se hace de esta manera porque lo que se muestra
		 * son los PERMISOS EFECTIVOS de cada usuario.
		 */
		if(userManager.isAdmin(currentUser)) {
			return messages.get(UserSiteRelationshipType.ADMINISTRATOR.name());
		}
		if(userManager.isModerator(currentUser)){
			return messages.get(UserSiteRelationshipType.MODERATOR.name());
		}
		if(userManager.isModerated(currentUser)) {
			return messages.get(UserSiteRelationshipType.MODERATED.name());
		}
		if (userManager.isRegularUser(currentUser)) {
			return messages.get(UserSiteRelationshipType.ACCEPTED.name());
		}
		return messages.get(UserSiteRelationshipType.NONE.name());
	}
	
	public void setMessageToShow(String message) {
		messageToShow = message;
	}
	
	public String getMultiUserCreatorURL() {
		return pageRenderLinkSource.createPageRenderLink(MultiUserCreator.class).toURI();
	}
}
