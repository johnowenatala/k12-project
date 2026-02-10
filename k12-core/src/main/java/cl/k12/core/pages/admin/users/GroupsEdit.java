package cl.k12.core.pages.admin.users;

import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.exception.ConstraintViolationException;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.Group;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.GroupManager;
import cl.k12.core.util.EventReturnConstants;

@Import( library = "UserAdministrator.js" )
//TODO: mover esta clase a un package propio y que use CSS propios o comunes.
public class GroupsEdit {
	
	@Inject
	private Messages messages;
	
	@Inject
	private GroupManager manager;
	
	@Component
	private Form groupEditor;


	@Property
	private Group group;

	/**
	 * Si se stá creando un grupo, es true, si se está editando, false
	 */
	@Property
	private boolean creatingGroup = false;

	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	

	Object onActivate(int groupId) {
		try {
			group = manager.loadGroup(groupId);
			if (group.isSystem()) {
				
			}
			accessControlManager.check(CoreAction.EDIT_GROUP.toAction(), null,group);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}
	
	Object onActivate() {
		// si no hay un grupo cargado es porque queríamos crear uno.
		try {
			if(group == null) {
				creatingGroup = true;
				accessControlManager.check(CoreAction.CREATE_GROUP.toAction(), null);
				group = manager.createNewGroup();
			}		
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}
	
	Integer onPassivate() {
		if(group==null || creatingGroup) return null;
		return group.getId();
	}
	
	void onValidateFormFromGroupEditor() {
		try {
			if(!groupEditor.getHasErrors()) {

				if (group.getId() == 0) {
					accessControlManager.check(CoreAction.CREATE_GROUP.toAction(), null);
				} else {
					accessControlManager.check(CoreAction.EDIT_GROUP.toAction(), null,group);
				}
				//intentamos guardarlo. Por si algo sale mal, capturamos el error, lo cual nos dirá pq no era válido.
				manager.saveGroup(group);
			}
		} catch (DatabaseException e) {
			if(e.getCause() != null && e.getCause() instanceof ConstraintViolationException) {
				if(e.getCause().getCause().getMessage().indexOf("name") >= 0) {
					groupEditor.recordError(messages.get("name-already-exists"));
				}
			}
		} catch (Exception e) {
			groupEditor.recordError(e.getLocalizedMessage());
		}
	}
	
	@InjectPage
	private GroupsList groupsList;
	
	Object onSuccessFromGroupEditor() {
		if(!groupEditor.getHasErrors()) {
			String messageKey = creatingGroup ? "groupCreated" : "groupModified";
			groupsList.setMessageToShow(messages.format(messageKey, group.getName()));
			return groupsList;
		}
		return GroupsList.class;
	}
	
	public String getSubmitLabel() {
		if(creatingGroup) {
			return messages.get("createSubmitLabel");
		} else {
			return messages.get("editSubmitLabel");
		}
	}
	
	public boolean isEditingUser() {
		return !creatingGroup;
	}
	
}
