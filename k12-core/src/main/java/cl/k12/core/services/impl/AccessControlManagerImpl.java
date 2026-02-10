package cl.k12.core.services.impl;

import static cl.k12.core.util.Defense.notNull;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import cl.k12.core.exceptions.AccessNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.CantCheckActionSecurityException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.K12SecurityException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.AccessLevel;
import cl.k12.core.model.Action;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Group;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourcePermission;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.ActionRegister;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.Defense;

public final class AccessControlManagerImpl implements AccessControlManager {
	
	private ActionRegister register;
	private UserManager userManager;
	private ResourceManager resourceManager;
	private Configuration config;
	private DAOFactory factory;
	private LocalizedMessages localizedMessages;
	
	private Logger logger;
	
	public AccessControlManagerImpl(Configuration config,
			ActionRegister register, UserManager userManager, 
			ResourceManager resourceManager, DAOFactory factory,
			LocalizedMessages localizedMessages,
			Logger logger) {
		this.config = config;
		this.register = register;
		this.userManager = userManager;
		this.resourceManager = resourceManager;
		this.factory = factory;
		this.localizedMessages = localizedMessages;
		this.logger = logger;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.AccessControlManager#check(java.lang.String, cl.k12.core.model.entities.Resource, java.lang.Object[])
	 */
	@Override
	public void check(String actionName, Resource resource, Object... params) throws ActionCheckFailureException {
		check(config.getActionIfAvailable(actionName), resource, params);
	}
	
	public void check(Action action, Resource resource, Object ... params) throws ActionCheckFailureException {
		notNull(action, "action");
		Messages messages = localizedMessages.forClass(AccessControlManagerImpl.class);
		boolean check = false;
		try {
			try {
				check = justCheckIt(getCurrentUser(), action, resource, params);	
				if (action.registerOnSuccess() && check) {
					register.register(getCurrentUser(), action, resource, params);
				}
				if (!check) {
					throw new ActionCheckFailureException(action,messages.format("not-enought-access",action.getLocalizedName(localizedMessages)));
				}
			} catch (ActionCheckFailureException e) {
				if (action.registerOnFailure()) {
					register.register(getCurrentUser(), action, resource, params);
				}
				throw e;
			}
		} catch (CantCheckActionSecurityException e) {
			throw new ActionCheckFailureException(action,messages.format("missing-action-extension", action.getLocalizedName(localizedMessages)),e);
		}
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.AccessControlManager#hasAccess(java.lang.String, cl.k12.core.model.entities.Resource, java.lang.Object[])
	 */
	@Override
	public boolean hasAccess(String actionName, Resource resource, Object... params) {
		return hasAccess(config.getActionIfAvailable(actionName), resource, params);
	}
	
	public boolean hasAccess(Action action, Resource resource, Object ... params) {
		try {
			return justCheckIt(getCurrentUser(), action, resource, params);
		} catch (K12SecurityException e) {
			return false;
		}
	}
	private boolean justCheckIt(User currentUser, Action action, Resource resource, Object ... params) throws CantCheckActionSecurityException, ActionCheckFailureException {
		AccessControlExtension extension = config.getExtension(action);
		return extension.check(currentUser, action, resource, params) && 
			(userManager.isAdmin(currentUser) || checkAccessLevel(action.getRequiredAccessLevel(),resource));
	}
	
	public void simpleChangeViewPermission(Resource resource, boolean everyone)
			throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		//check(action, resource)
		ResourcePermission p = resource.getPermission();
//		Map<User,AccessLevel> ual = p.getUserAccessLevel();
//		Set<User> users = ual.keySet();
//		for (User user : users) {
//			if (ual.get(user).compareTo(AccessLevel.VIEW) <=0) {
//				
//			}
//		}
		p.setEveryoneAccess(everyone?AccessLevel.VIEW:AccessLevel.NONE);
		p.setUsersAccess(AccessLevel.VIEW);
		try {
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	
	public void simpleAddEditor(Resource resource, User user) throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		Defense.notNull(user, "user");
		resource.getPermission().getUserAccessLevel().put(user, AccessLevel.VIEW_AND_EDIT);
		try {
			factory.flush();
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	
	public void simpleAddEditor(Resource resource, Group group) throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		Defense.notNull(group, "group");
		resource.getPermission().getGroupAccessLevel().put(group, AccessLevel.VIEW_AND_EDIT);
		try {
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	
	public void simpleRemove(Resource resource, User user) throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		Defense.notNull(user, "user");
		resource.getPermission().getUserAccessLevel().remove(user); 
		try {
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	
	public void simpleRemove(Resource resource, Group group) throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		Defense.notNull(group, "group");
		resource.getPermission().getGroupAccessLevel().remove(group); 
		try {
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void simpleDenyViewPermissions(Resource resource)
			throws AccessNotAllowedException {

		Defense.notNull(resource, "resource");
		//check(action, resource)
		resource.getPermission().setEveryoneAccess(AccessLevel.NONE);
		resource.getPermission().setUsersAccess(AccessLevel.NONE);
		try {
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	

	public void simpleAddViewer(Resource resource, User user) throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		Defense.notNull(user, "user");
		resource.getPermission().getUserAccessLevel().put(user, AccessLevel.VIEW);
		try {
			factory.flush();
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	
	public void simpleAddViewer(Resource resource, Group group) throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		Defense.notNull(group, "group");
		resource.getPermission().getGroupAccessLevel().put(group, AccessLevel.VIEW);
		try {
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
	}
	

	public List<Resource> copyPermissionsToChildren(Resource resource) throws AccessNotAllowedException {
		Defense.notNull(resource, "resource");
		List<Resource> failResources = new ArrayList<Resource>();
		if (!(resource instanceof Folder)) {
			return failResources;
		}
		check(CoreAction.EDIT_RESOURCE_PERMISSION_READ_TO_COPY.toAction(), resource,"to-children");
		ResourcePermission sourcePermission = resource.getPermission();
		Folder folder = (Folder)resource;
		for (Resource child : folder.children()) {
			try {
				child = resourceManager.get(child.getId(),ResourceVersion.NEXT);
				failResources.addAll(applyPermissionsToRecursive(child, sourcePermission));
			} catch (UnhandleableException e) {
				logger.error("unhandeable load at resource " + child);
				failResources.add(child);
			} catch (DatabaseException e) {
				logger.error("DatabaseException on load at resource " + child);
				failResources.add(child);
			}
//			//prueba
//			try {
//				applyPermission(resource, sourcePermission);
//			} catch (AccessNotAllowedException e) {
//				failResources.add(resource);
//			}
//			return failResources;
//			//hasta aqui, esta linea es la real
		}
		return failResources;
	}
	private List<Resource> applyPermissionsToRecursive(Resource resource,ResourcePermission sourcePermission) {
		List<Resource> failResources = new ArrayList<Resource>();
		try {
			applyPermission(resource, sourcePermission);
		} catch (AccessNotAllowedException e) {
			failResources.add(resource);
		}
		if (!(resource instanceof Folder)) {
			return failResources;
		}
		Folder folder = (Folder)resource;
		for (Resource child : folder.children()) {
			try {
				child = resourceManager.get(child.getId(),ResourceVersion.NEXT);
				failResources.addAll(applyPermissionsToRecursive(child, sourcePermission));
			} catch (UnhandleableException e) {
				logger.error("unhandeable load (2) at resource " + child);
				failResources.add(child);
			} catch (DatabaseException e) {
				logger.error("DatabaseException on load (2) at resource " + child);
				failResources.add(child);
			}
		}
		return failResources;
	}
	
	@Override
	public void applyPermission(Resource resource, ResourcePermission sourcePermission)
			throws AccessNotAllowedException {
		check(CoreAction.EDIT_RESOURCE_PERMISSION_APPLY.toAction(), resource, sourcePermission);
		ResourcePermission permission = resource.getPermission();
//		switch (sourcePermission.getEveryoneAccess()) {
//		case VIEW_AND_EDIT:
//			permission.setEveryoneAccess(AccessLevel.VIEW_AND_EDIT);
//			break;
//		case VIEW:
//			permission.setEveryoneAccess(AccessLevel.VIEW);
//			break;
//		default:
//			permission.setEveryoneAccess(AccessLevel.NONE);
//			break;
//		}
		permission.setEveryoneAccess(sourcePermission.getEveryoneAccess());
		permission.setUsersAccess(sourcePermission.getUsersAccess());
		permission.getUserAccessLevel().clear();
		permission.getGroupAccessLevel().clear();
		
		permission.getUserAccessLevel().putAll(sourcePermission.getUserAccessLevel());
		permission.getGroupAccessLevel().putAll(sourcePermission.getGroupAccessLevel());
		try {
			resourceManager.save(resource);
		} catch (UnhandleableException e) {
			throw new AccessNotAllowedException(e);
		} catch (DatabaseException e) {
			throw new AccessNotAllowedException(e);
		}
	}
	
	public void changeAllUsersPermission(Resource where, AccessLevel accessLevel) throws AccessNotAllowedException {
		throw new UnsupportedOperationException("Not yet implemented");
	}

	public void changeEveryonePermission(Resource where, AccessLevel accessLevel) throws AccessNotAllowedException {
		throw new UnsupportedOperationException("Not yet implemented");
	}

	public void changePermission(Resource where, User user, AccessLevel accessLevel) throws AccessNotAllowedException {
		throw new UnsupportedOperationException("Not yet implemented");
	}

	public void changePermission(Resource where, Group group, AccessLevel accessLevel) throws AccessNotAllowedException {
		throw new UnsupportedOperationException("Not yet implemented");
	}

	public void resetPermission(Resource where) throws AccessNotAllowedException {
		throw new UnsupportedOperationException("Not yet implemented");
	}
		
	private boolean checkAccessLevel(AccessLevel requiredAccessLevel, Resource resource) {
		User currentUser = getCurrentUser();
		switch (requiredAccessLevel) {
			case NONE:
				return true;
			case FORBIDDEN:
				return false;
			case MODERATE_ON_RESOURCE:
			case MODERATE:
				//si no esta en grupo moderadores => return false
				if (!userManager.isModerator(currentUser)) {
					//hay una excepcion, y es que sea el dueño del recurso
					if (resource == null || 
							resource.getPermission() == null || 
							!resource.getPermission().getOwner().equals(currentUser)
							) {
						return false;
					}
				}
			case PUBLISH_ON_RESOURCE:
			case PUBLISH:
				//si esta en grupo moderados => return false
				if (userManager.isModerated(currentUser)){
					return false;
				}
				//si no es un usuario aceptado por el sitio, nop
				if (!userManager.isRegularUser(currentUser)) {
					return false;
				}
				//entonces queda ver si tiene permisos VIEW_AND_EDIT
				if (requiredAccessLevel.compareTo(AccessLevel.VIEW_AND_EDIT) >0) {					
					requiredAccessLevel = AccessLevel.VIEW_AND_EDIT;
				} else {					
					requiredAccessLevel = AccessLevel.VIEW;
				}
			default:
				//VIEW y VIEW_AND_EDIT
				if (resource == null) {
					//No hay recurso, entonces aca no hay nada más que decir, ahora depende de la extensión...
					return true;
				}
				ResourcePermission permission = resource.getPermission();
				AccessLevel accessLevel;
				if (permission == null) {
					//El recurso no tiene permisos asociados, entonces no hay ningun acceso granted. Nop!
					return false;
				}
				//si es el usuario anonimo
				if (currentUser == null || currentUser == User.ANONYMOUS) {
					//Si hay accesso everyone, entonces si
					accessLevel = permission.getEveryoneAccess();
					if (requiredAccessLevel.compareTo(accessLevel) <=0) {
						return true;
					}
					//Usuario anonimo. Nada mas que hacer.
					return false;
				}
				//veamos si es el duenio del recurso
				if (resource != null && 
//						resource.getPermission() != null && 
						permission.getOwner().equals(currentUser)
						) {
					return true;
				}
				//ahora veamos acceso al usuario
				if (permission.getUserAccessLevel().containsKey(currentUser)) {
					accessLevel = permission.getUserAccessLevel().get(currentUser);
					if (requiredAccessLevel.compareTo(accessLevel) <=0) {
						return true;
					}
					return false;
				}
				//ahora para los grupos del usuario
				for (Group group : currentUser.getGroups()) {			
					if (permission.getGroupAccessLevel().containsKey(group)) {
						accessLevel = permission.getGroupAccessLevel().get(group);
						if (requiredAccessLevel.compareTo(accessLevel) <=0) {
							return true;
						}
						return false;
					}
				}
				//Finalmente, veamos por acceso a cualquier usuario válido en el sitio
				
				accessLevel = permission.getUsersAccess();
				if (requiredAccessLevel.compareTo(accessLevel) <=0) {
					return true;
				}
				return false;
		}
	}

	private User getCurrentUser() {
		return userManager.getCurrentUser();
	}
	
}
