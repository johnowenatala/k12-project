package cl.k12.core.extensions.internal;

import java.util.Arrays;
import java.util.List;

import cl.k12.core.model.AccessLevel;
import cl.k12.core.model.Action;
import cl.k12.core.services.LocalizedMessages;

import static cl.k12.core.model.AccessLevel.*;

public enum CoreAction {
	BLOCK_LOGIN(NONE),
	LOGIN_SUCCESS(NONE),
	LOGIN_FAIL(NONE),
	LOGOUT(NONE),
	VIEW_RESOURCE(VIEW,false,false),
	VIEW_RESOURCE_NON_CURRENT(VIEW_AND_EDIT,false),
	EDIT_RESOURCE(VIEW_AND_EDIT),
	INFO_RESOURCE(VIEW,false),
	PUBLISH_RESOURCE(PUBLISH),
	PUBLISH_RESOURCE_MODERATED(VIEW_AND_EDIT),
	MODERATE_RESOURCE(MODERATE),
	LIST_FOLDER(VIEW),
	CREATE_RESOURCE(VIEW_AND_EDIT),
	DELETE_RESOURCE(VIEW_AND_EDIT),
	MOVE_RESOURCE(VIEW_AND_EDIT),
	COPY_RESOURCE(VIEW),
	EDIT_MAIN_MENU(FORBIDDEN),
	EDIT_MAIN_MENU_RENAME(FORBIDDEN),
	EDIT_MAIN_MENU_ORDER(FORBIDDEN),
	EDIT_MAIN_MENU_REMOVE(FORBIDDEN),
	EDIT_MAIN_MENU_ADD(FORBIDDEN),
	EDIT_MAIN_MENU_CHANGE_TARGET(FORBIDDEN),
	EDIT_RESOURCE_PERMISSION(VIEW_AND_EDIT,false),
	EDIT_RESOURCE_PERMISSION_CHANGE_VIEW(VIEW_AND_EDIT),
	EDIT_RESOURCE_PERMISSION_CHANGE_EDIT(VIEW_AND_EDIT),
	EDIT_RESOURCE_PERMISSION_READ_TO_COPY(VIEW,false),
	EDIT_RESOURCE_PERMISSION_APPLY(VIEW_AND_EDIT),
	VIEW_RESOURCE_ON_TREE_SELECTOR(VIEW,false,false),
	EDIT_SITE_CONFIGURATION(FORBIDDEN),
	EDIT_SITE_CONFIGURATION_CHANGE_INDEX_RESOURCE(FORBIDDEN),
	EDIT_SITE_CONFIGURATION_RENAME_SITE(FORBIDDEN),
	LIST_USERS(FORBIDDEN),
	VIEW_USER(NONE),
	EDIT_USER(NONE),
	PRIVILEGED_EDIT_USER(FORBIDDEN),
	CREATE_USER(FORBIDDEN),
	LIST_GROUPS(FORBIDDEN),
	VIEW_GROUP(FORBIDDEN),
	EDIT_GROUP(FORBIDDEN),
	CREATE_GROUP(FORBIDDEN),
	SEND_SITE_NOTIFICATION(FORBIDDEN),
	

	MODERATE_MODERABLE(MODERATE_ON_RESOURCE),
	PUBLISH_MODERABLE_MODERATED(VIEW),
	;
	
	private static final String prefix = "CORE_";
	private static final int prefixSize = prefix.length();
	
	private final AccessLevel requiredAccessLevel;
	private final Action action;
	
	/**
	 * Registra la acción si y sólo si su chequeo es exitoso 
	 * @param requiredAccessLevel
	 */
	private CoreAction(AccessLevel requiredAccessLevel) {
		this(requiredAccessLevel,true,false);
	}
	/**
	 * Con onSucess = true se registra el suceso si y sólo si el chequeo de
	 * permiso es exitoso. En el fondo, se registra suponiendo que la acción
	 * se ejecuta.
	 * 
	 * Son false se registra el suceso si y sólo si el chequeo de
	 * permiso es fallido. En el fondo, con false registra sólo si el usuario
	 * intentaba hacer algo que no tiene permitido, tal vez un intento de violación
	 * de seguridad.
	 * @param requiredAccessLevel
	 * @param onSuccess
	 */
	private CoreAction(AccessLevel requiredAccessLevel,boolean onSuccess) {
		this(requiredAccessLevel,onSuccess,!onSuccess);
	}
	private CoreAction(AccessLevel requiredAccessLevel,boolean registerOnSuccess,boolean registerOnFailure) {
		this.requiredAccessLevel = requiredAccessLevel;
		this.action = new Action(prefix + name(),requiredAccessLevel,registerOnSuccess,registerOnFailure) {
			@Override
			public String getLocalizedName(LocalizedMessages local) {
				return CoreAction.this.getLocalizedName(local);
			}
		};
	}
	
	public final String getName() {
		return name();
	}
	
	public String getLocalizedName(LocalizedMessages local) {
		return local.forClass(CoreAction.class).get(name());
	}
	
	public final AccessLevel getRequiredAccessLevel() {
		return requiredAccessLevel;
	}
	
	public final Action toAction() {
		return action;
	}
	
	public static CoreAction valueOf(Action action) {
		String name = action.getName();
		if (name.length() <= prefixSize || !name.startsWith(prefix)) {
			name = "";
		} else {
			name = name.substring(prefixSize);
		}
		return valueOf(name);
	}
	
	private static final List<Action> actionValues;
	static {
		CoreAction[] coreActions = values();
		Action[] actions = new Action[coreActions.length];
		for (int i = 0; i < coreActions.length; i++) {
			actions[i] = coreActions[i].toAction();
		}
		actionValues = Arrays.asList(actions);
	}
		
	public static List<Action> actions() {
		return actionValues;
	}
}
