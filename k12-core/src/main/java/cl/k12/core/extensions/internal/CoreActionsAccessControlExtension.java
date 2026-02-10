package cl.k12.core.extensions.internal;

import static cl.k12.core.extensions.internal.CoreAction.*;

import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.extensions.AbstractExtension;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.Action;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.UserManager;
import cl.k12.core.services.impl.Messages;
import cl.k12.core.util.SafeCast;

public class CoreActionsAccessControlExtension extends AbstractExtension implements
		AccessControlExtension {

	public static final String name = "CoreAccessControl";
	public static final short version = (short)1;
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.AccessControlExtension);
	
	@Inject
	private AccessControlManager manager;
	
	@Inject
	private UserManager userManager;
	
	public CoreActionsAccessControlExtension(LocalizedMessages localizedMessages,
			ServiceResources serviceResources) {
		super(localizedMessages, serviceResources);
	}

	public String name() {
		return name;
	}

	public short version() {
		return version;
	}

	public ExtensionHeader getHeader() {
		return header;
	}
	
	public List<Action> actions() {
		return CoreAction.actions();
	}
	
		
	/**
	 * {@link CoreAction#BLOCK_LOGIN} ................... => {@link cl.k12.core.pages.Login#doLogin(String, String)} 
	 * {@link CoreAction#LOGIN_SUCCESS} ,,,,,,,,,,,,,,,,,,,,,,, => {@link cl.k12.core.pages.Login#doLogin(String, String)} 
	 * {@link CoreAction#LOGOUT} ...................... => {@link cl.k12.core.services.impl.UserManagerImpl#logout()}
	 * {@link CoreAction#VIEW_RESOURCE} ,,,,,,,,,,,,,,, => {@link cl.k12.core.pages.ViewCore#onActivate()}
	 * {@link CoreAction#VIEW_RESOURCE_NON_CURRENT} ... => {@link cl.k12.core.pages.ViewCore#onActivate()}
	 * {@link CoreAction#EDIT_RESOURCE} ,,,,,,,,,,,,,,, => {@link cl.k12.core.pages.EditCore#onActivate()}
	 * {@link CoreAction#}    => {@link }
	 */
	public boolean check(User user, Action action, Resource resource,
			Object... params) throws ActionCheckFailureException {
		Messages messages = localizedMessages.forClass(getClass());
		CoreAction coreAction = CoreAction.valueOf(action);
		try {
			switch (coreAction) {
				case LIST_FOLDER:
					if (user == User.ANONYMOUS) {
						return false;
					}
					break;
				case COPY_RESOURCE:					
					copyResource(user, resource, (Folder)params[0], messages);
					break;
				case MOVE_RESOURCE:					
					moveResource(user, resource, (Folder)params[0], messages);
					break;
				case DELETE_RESOURCE:
					deleteResource(user, resource, messages);
					break;
				case VIEW_USER:
				case EDIT_USER:
					if (userManager.isAdmin(user) || user.equals(params[0])) { //uno puede verse a si mismo
						return true;
					}
					return false;
				case SEND_SITE_NOTIFICATION:
					//TODO: El poder o no debiera depender del sitio
					break;
				case MODERATE_MODERABLE:
				case PUBLISH_MODERABLE_MODERATED:
					//TODO: Esto actualmente no se implementa.
					return false;
				case VIEW_RESOURCE:
					if (SafeCast.is(resource, Folder.class)) {
						return manager.hasAccess(LIST_FOLDER.toAction(), resource);
					}
				default:
					break;
			}
			return true;
		} catch (NullPointerException e) {
			throw new ActionCheckFailureException(action,messages.format("missing-arguments", action.getLocalizedName(localizedMessages)));
		} catch (ClassCastException e) {
			throw new ActionCheckFailureException(action,messages.format("wrong-arguments", action.getLocalizedName(localizedMessages)));
		}
	}
	
//	private void tryLogin(String username,Messages messages) throws ActionCheckFailureException {
//		throw new ActionCheckFailureException(TRY_LOGIN.toAction(),messages.get("login-tries-exceeded"));
//	}
	
	private void deleteResource(User user, Resource resource, Messages messages) throws ActionCheckFailureException {
		if (user == User.ANONYMOUS || !manager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), resource.getParent())) {
			throw new ActionCheckFailureException(DELETE_RESOURCE.toAction(),messages.format("delete-failure",resource.getName()));
		}
	}
	
	private void moveResource(User user, Resource resource, Folder destination, Messages messages) throws ActionCheckFailureException {
		if (user == User.ANONYMOUS || //veamos si tiene permiso de sacar el resurso de donde esta 
				!manager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), resource.getParent()) ||
				// y si tambien puede crear el recurso en la carpeta de destino
				!manager.hasAccess(CoreAction.CREATE_RESOURCE.toAction(), destination) ) {
			throw new ActionCheckFailureException(MOVE_RESOURCE.toAction(),messages.format("move-failure",resource.getName(), destination.getName()));
		}
	}
	
	private void copyResource(User user, Resource resource, Folder destination, Messages messages) throws ActionCheckFailureException {
		if (user == User.ANONYMOUS || //veamos si tiene permiso de crear la copia en la carpeta de destino
				!manager.hasAccess(CoreAction.CREATE_RESOURCE.toAction(), destination) ) {
			throw new ActionCheckFailureException(COPY_RESOURCE.toAction(),messages.format("copy-failure",resource.getName(), destination.getName()));
		}
	}
}
