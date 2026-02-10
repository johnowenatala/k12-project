package cl.k12.core.pages.admin.users;

import java.util.List;

import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.components.InPlaceEditor;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.Group;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.GroupManager;
import cl.k12.core.util.EventReturnConstants;

@Import( library = {"UsersList.js","../../../js/RolloverMenu.js"} )
//TODO: mover esta clase a un package propio
public class GroupsList {

	@Inject
	private GroupManager groupManager;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@SuppressWarnings("unused")
	@Component(parameters = { "value=currentGroup.name", "align = left", "context=currentGroup.id", "size=10", "elementId=prop:currentGroup.id" })
	private InPlaceEditor nameEditor;
	
	private List<Group> groups = null;
	
	@Property
	private String groupsContainerId = "groupListing";
	
	@SuppressWarnings("unused")
	@Property
	private Group currentGroup;
	
	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	
	@Persist(PersistenceConstants.FLASH)
	private String messageToShow;

	Object onActivate() {
		try {
			accessControlManager.check(CoreAction.LIST_GROUPS.toAction(), null);
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.CONTINUE;
	}
	
	//TODO: crear un JS asociado a esta página y limpiar el que se está sobrecargando de usuario
	void afterRender() {
		javaScriptSupport.addScript("UsersList.createNewGroupURL = '%s';", pageRenderLinkSource.createPageRenderLink(GroupsEdit.class));
		javaScriptSupport.addScript("UsersList.editGroupURL = '%s';", pageRenderLinkSource.createPageRenderLinkWithContext(GroupsEdit.class, "_CONTEXT_"));
		javaScriptSupport.addScript("UsersList.listUsersURL = '%s';", pageRenderLinkSource.createPageRenderLink(UsersList.class));
		if(messageToShow != null) {
			javaScriptSupport.addScript("UsersList.updateMessage('%s');", messageToShow);
		}
		
		javaScriptSupport.addScript("new RolloverMenuContainer('%s', '%s', '%s')", groupsContainerId, "a.user_change", "div.userDialog");
	}
	
	@CommitAfter
	void onDeleteGroup(int groupId) {
		try {
			groupManager.deleteGroup(groupId);
//			messageToShow = "Grupo eliminado exitosamente";
		} catch (DatabaseException e) {
			e.printStackTrace();
			messageToShow = "El grupo no pudo ser eliminado:" + e.getMessage();
		}
	}
	
	@CommitAfter
	@OnEvent(component = "nameEditor", value = InPlaceEditor.SAVE_EVENT)
	void actionFromResourceNameEditor(int id, String newName) throws DatabaseException, ActionCheckFailureException {
		accessControlManager.check(CoreAction.EDIT_GROUP.toAction(), null, id);
		groupManager.rename(id, newName);
	}

	public List<Group> getGroups() {
		if (groups == null) {
			groups = groupManager.listGroups();
		}
		return groups;
	}
	
	public void setMessageToShow(String message) {
		messageToShow = message;
	}
	
}
