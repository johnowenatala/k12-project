package cl.k12.core.pages.admin.users;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.FieldValidator;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.Validate;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.PasswordField;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.FieldValidatorSource;
import org.apache.tapestry5.services.ValueEncoderSource;
import org.hibernate.exception.ConstraintViolationException;

import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.UserRole;
import cl.k12.core.model.UserSiteRelationshipType;
import cl.k12.core.model.entities.Group;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;

@Import( library = {"UserAdministrator.js"} )
public class UsersEdit {
	
	@Inject
	private AccessControlManager accessControlManager;
	
	/**
	 * Si se stá creando un usuario, es true, si se está editando, false
	 */
	@Property
	private boolean creatingUser = false;
	
	@SuppressWarnings("unused")
	@Inject
	@Path("${core.images}/select.png")
	@Property(write=false)
	private Asset selectImgAsset;
	
	@SuppressWarnings("unused")
	@Inject
	@Path("${core.images}/deselect.png")
	@Property(write=false)
	private Asset deselectImgAsset;

	@InjectPage
	private ResourceHandlingError errorPage;
	@Inject
	private DAOFactory factory;
	
	@Inject
	private FieldValidatorSource fieldValidatorSource;

	@Inject
	private UserManager manager;


	@Inject
	private Messages messages;

	@Component
	private PasswordField plainPassword;

	@Property(write=false)
	private boolean priviligedEdit;

	@Property
	private String repeatedPassword;

	//	@Component(parameters={"validate=prop:asd"})
	@Component
	private PasswordField repeatPassword;

	@Component
	private TextField rut;
	@Component
	private TextField email;
	
	@Property
	private User user;
	
	@Property
	@Validate("required")
	private UserRole userProfile;
	
	@Property
	private UserSiteRelationshipType userPrivileges;
	
	@Component
	private Form userEditor;
	
	@Component
	private TextField username;

	@InjectPage
	private UsersView usersView;
	
	public boolean getCanListUsers() {
		return accessControlManager.hasAccess(CoreAction.LIST_USERS.toAction(), null);
	}
	
	public ValueEncoder<Group> getGroupsEncoder() {
		return valueEncoderSource.getValueEncoder(Group.class);
	}
	
	@Inject
	private ValueEncoderSource valueEncoderSource;
	
	public Object getGroupsModel() {
		Map<Group, String> groupIdsAndNames = new HashMap<Group, String>();
		List<Group> groups = factory.getGroupDAO().findAllOnThisSite();
		for (Group group : groups) {
			groupIdsAndNames.put(group, group.getName());
		}
		return groupIdsAndNames;
		
//		return new GenericMultipleSelectModel<Group>(factory.getGroupDAO().findAllOnThisSite(),Group.class,"name","id",propertyAccess);
//		return new GenericSelectionModel<Group>(new ArrayList<Group>(user.getGroups()),"name",propertyAccess);
	}
	
	public List<Group> getGroupsSelected() {
		return new ArrayList<Group>(user.getGroups());
	}
	
	public boolean getOwnUserDisabled() {
		if(manager.getCurrentUser().equals(user)) {
			return true;
		}
		return false;
	}

	/**
	 * 
	 * @return validador de required si se está creando un usuario, y un intento de validador nulo si no.
	 */
	@SuppressWarnings("unchecked")
	public FieldValidator<String> getPlainPasswordValidator() {
		if(creatingUser) {
			return fieldValidatorSource.createValidator(plainPassword, "required", null);
		}
		return fieldValidatorSource.createValidator(plainPassword, "min", "0");
	}
	
	public String getSubmitLabel() {
		if(creatingUser) {
			return messages.get("createSubmitLabel");
		} else {
			return messages.get("editSubmitLabel");
		}
	}
	
//	public Profile getUserProfile() {
//		return manager.getProfile(user);
//	}
	
	public boolean isEditingUser() {
		return !creatingUser;
	}
	
	public void setGroupsSelected(List<Group> groups) {
		Set<Group> a = new HashSet<Group>(groups);
		user.setGroups(a);
	}
	
	Object onActivate() {
		try {
			if(user == null) {
				// si no hay un usuario cargado es porque queríamos crear uno.
				creatingUser = true;
				accessControlManager.check(CoreAction.CREATE_USER.toAction(), null);
				user = manager.createNewUser();
				userPrivileges = UserSiteRelationshipType.ACCEPTED;
				priviligedEdit = true;
//			} else {
//				userProfile = manager.getFirstRoleOnFirstSite(user);
//				userPrivileges = manager.getPrivileges(user);
			}
		} catch (Exception e) {
			e.printStackTrace();
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}

	Object onActivate(int userId) {
		try {
			user = manager.loadUser(userId);
			if(user.equals(manager.getCurrentUser()) && !user.isModifiable()) {
				return errorPage.setMessage("Esta cuenta de usuario no es modificable.");
			}
			priviligedEdit = accessControlManager.hasAccess(CoreAction.PRIVILEGED_EDIT_USER.toAction(), null);
			if (priviligedEdit) {
				//solo registro
				accessControlManager.check(CoreAction.PRIVILEGED_EDIT_USER.toAction(), null,user);
			} else {
				accessControlManager.check(CoreAction.EDIT_USER.toAction(), null,user);
			}
			userProfile = manager.getFirstRoleOnFirstSite(user);
			userPrivileges = manager.getPrivileges(user);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}
	
	Object onFailureFromUserEditor() {
		return null;
	}
	
	Integer onPassivate() {
		if(user==null || creatingUser) return null;
		return user.getId();
	}
	
	
	Object onSuccessFromUserEditor() {
		String messageKey = creatingUser ? "userCreated" : "userModified";
		usersView.setMessageToShow(messages.format(messageKey, user.getUsername()));
		usersView.setUser(user);
		return usersView;
	}
	
	void onValidateFormFromUserEditor() {
		if(user.getPlainPassword() != null && !user.getPlainPassword().equals(repeatedPassword)) {
			userEditor.recordError(repeatPassword, messages.get("repeatPassword-bethesame-message"));
		} 
		try {
			if(!userEditor.getHasErrors()) {
//				if (creatingUser) {
//				} else if (priviligedEdit) {
//					accessControlManager.check(CoreAction.PRIVILEGED_EDIT_USER.toAction(), null,user);
//				} else {
//					accessControlManager.check(CoreAction.EDIT_USER.toAction(), null,user);
//				}
				//intentamos guardarlo. Por si algo sale mal, capturamos el error, lo cual nos dirá pq no era válido.
				if (priviligedEdit) {
					manager.saveUser(user);
					manager.relate(user, userPrivileges);
				} else {
					manager.saveUser(user);
				}
				manager.setFirstRoleOnFirstSite(user, userProfile);
			}
		} catch (Exception e) {
			recordErrors(e);
		}
	}
	
	private void recordErrors(Exception e) {
		Throwable t = e;
		boolean errorFound = false;
		while(t != null) {
			if(t instanceof ConstraintViolationException) {
				Throwable e2 = t.getCause();
				if(e2.getMessage().indexOf("Duplicate") >= 0) {
					 if(user.getEmail() != null && e2.getMessage().indexOf(user.getEmail()) >= 0) {
						userEditor.recordError(email, messages.get("email-already-exists"));
						errorFound = true;
						break;
					} else if(e2.getMessage().indexOf(user.getUsername()) >= 0) {
						userEditor.recordError(username, messages.get("username-already-exists"));
						errorFound = true;
						break;
					} else if(user.getRut() != null && e2.getMessage().indexOf(user.getRut()) >= 0) {
						userEditor.recordError(rut, messages.get("rut-already-exists"));
						errorFound = true;
						break;
					}
				}
			}
			t = (t == t.getCause() ? null : t.getCause());
		}
		if(!errorFound) {
//			e.printStackTrace();
			userEditor.recordError(e.getLocalizedMessage());
		}
	}
	
	private static final UserSiteRelationshipType[] acceptableUserPrivileges = {UserSiteRelationshipType.MODERATED,UserSiteRelationshipType.ACCEPTED,UserSiteRelationshipType.MODERATOR,UserSiteRelationshipType.ADMINISTRATOR};
	
	private Map<UserSiteRelationshipType,String> userPrivilegesModel = null;
	
	public Map<UserSiteRelationshipType,String> getUserPrivilegesModel() {
		if (userPrivilegesModel == null) {
			userPrivilegesModel = new EnumMap<UserSiteRelationshipType, String>(UserSiteRelationshipType.class);
			for (UserSiteRelationshipType type : acceptableUserPrivileges) {
				userPrivilegesModel.put(type, messages.get(type.name()));
			}
		}
		return userPrivilegesModel;
	}
	
	@OnEvent(component = "username", value = "blur")
	public JSONObject onBlurEvent(String value) {
		boolean available = !manager.existsUsername(value);
		return new JSONObject().put("available", available);
	}
}
