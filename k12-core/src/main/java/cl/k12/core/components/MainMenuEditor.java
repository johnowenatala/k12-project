package cl.k12.core.components;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.Menu;
import cl.k12.core.model.entities.MenuItem;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;

/*
 * TODO: Responder con exito/fracaso las operaciones aqui realizadas por ajax
 */
@Import( library = {"MainMenu.js","${tapestry.scriptaculous}/dragdrop.js"})
public class MainMenuEditor {

	@Inject
	private Configuration config;
	
	@Inject
	private DAOFactory factory;
	
	@Inject
	private Request request;

	@Inject
	private Messages messages;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private UserSessionState sessionState;

	private Menu mainMenu;
	
	@Inject
	private Block mainMenuContent;

	@Inject
	private Block menuButtonTargetChoserBlock;
	
	@Inject
	private Block blankBlock;

	@Inject
	private AccessControlManager accessControlManager;
	
	@SuppressWarnings("unused")
	@Property
	private MenuItem currentMenuItem;
	
	@SuppressWarnings("unused")
	@Property
	private String newExternalLink;

	@SuppressWarnings("unused")
	@Property
	private long newResourceId;
	
	private static String containerDivId = "SiteMenu";
	
	public String getContainerDivId() {
		return containerDivId;
	}

	void afterRender() {
		javaScriptSupport.addScript(
			"$('%s').delegators('click', { " +
				"'div.closedMenu': MenuBehaviors.closedMenuEventHandler, " +
				"'div.openedMenu': MenuBehaviors.openedMenuEventHandler" +
			"});",
			containerDivId
		);
	}

	Object onActionFromEditMenuButton() {
		if (sessionState.isLoggedIn()) {
			sessionState.setEditingMenu(!isEditingMenu());
		} else {
			sessionState.setEditingMenu(false);
		}
		if(request.isXHR()) {
			return mainMenuContent;
		} else {
			return null;
		}
	}
	
	Block onShowTargetDialog(long menuItemId) {
		currentMenuItem = getMenuItem(menuItemId);
		return menuButtonTargetChoserBlock;
	}
	
	void onPrepareForSubmit(long menuItemId) {
		currentMenuItem = getMenuItem(menuItemId);
	}
	
	Block onSuccessFromExternalTargetChoosing() {
		return blankBlock;
	}

	Block onSuccessFromResourceTargetChoosing() {
		factory.commit();
		return blankBlock;
	}

	Block onActionFromAddMenuButton() {
		try {
			//TODO: responder con exito/fracaso en el lado del cliente
			accessControlManager.check(CoreAction.EDIT_MAIN_MENU_ADD.toAction(), null);
			MenuItem menuItem = MenuItem.createNewMenuButton(messages.get("newMenuItemText"), (short)(getMainMenu().getMenuItems().size()+1));
			getMainMenu().getMenuItems().add(menuItem);
			factory.commit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mainMenuContent;
	}

	Block onActionFromAddMenuContainer() {
		try {
			//TODO: responder con exito/fracaso en el lado del cliente
			accessControlManager.check(CoreAction.EDIT_MAIN_MENU_ADD.toAction(), null);
			MenuItem menuItem = MenuItem.createNewMenuContainer(messages.get("newMenuItemContainerText"), (short)(getMainMenu().getMenuItems().size()+1));
			getMainMenu().getMenuItems().add(menuItem);
			factory.commit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mainMenuContent;
	}

	Block onAddSubmenuItem(long submenuId) {
		try {
			//TODO: responder con exito/fracaso en el lado del cliente
			accessControlManager.check(CoreAction.EDIT_MAIN_MENU_ADD.toAction(), null,submenuId);
			MenuItem submenu = getMenuItem(submenuId);
			MenuItem submenuItem = MenuItem.createNewSubmenuButton(messages.get("newSubmenuItemText"), (short)(submenu.getMenuItems().size()+1));
			submenu.getMenuItems().add(submenuItem);
			factory.commit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mainMenuContent;
	}

	Block onRemoveSubmenuButton(long buttonId, long submenuId) {
		try {
			//TODO: responder con exito/fracaso en el lado del cliente
			accessControlManager.check(CoreAction.EDIT_MAIN_MENU_REMOVE.toAction(), null,buttonId,submenuId);
			MenuItem submenu = getMenuItem(submenuId);
			MenuItem button = getMenuItem(buttonId);
			submenu.getMenuItems().remove(button);
			factory.getMenuItemDAO().doDelete(buttonId);
			factory.commit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return mainMenuContent;
	}

	Block onRemoveButton(long buttonId) {
			try {
				//TODO: responder con exito/fracaso en el lado del cliente
				accessControlManager.check(CoreAction.EDIT_MAIN_MENU_REMOVE.toAction(), null,buttonId);
				getMainMenu().getMenuItems().remove(getMenuItem(buttonId));
				factory.getMenuItemDAO().doDelete(buttonId);
				factory.commit();
			} catch (Exception e) {
				e.printStackTrace();
			}
			return mainMenuContent;
		}

	//TODO: responder con exito/fracaso en el lado del cliente
	void onUpdateSortOrder() {
		try {
			accessControlManager.check(CoreAction.EDIT_MAIN_MENU_ORDER.toAction(), null);
			String[] menuItemsIds = request.getParameters("newMenuOrder[]");
			long menuItemId;
			short sortCounter = 1;
			for(String menuItemIdString : menuItemsIds) {
				menuItemId = Long.parseLong(menuItemIdString);
				MenuItem menuItem = getMenuItem(menuItemId);
				menuItem.setSortOrder(sortCounter++);
			}
			factory.commit();
		} catch (NumberFormatException e) {
		} catch (Exception e) {
		}
	}
	
	@OnEvent(value = InPlaceEditor.SAVE_EVENT)
	boolean actionFromMenuNameEditor(long id, String newName) throws DatabaseException, ActionCheckFailureException {
		accessControlManager.check(CoreAction.EDIT_MAIN_MENU_RENAME.toAction(), null,id,newName);
		executeActionFromMenuNameEditor(id, newName);
		return false;
	}
	
	public Menu getMainMenu() {
		if(mainMenu == null) {
			mainMenu = factory.getMenuDAO().doRetrieve(config.getMainMenu().getId(), false);
		}
		return mainMenu;
	}

	public boolean isEditingMenu() {
		return sessionState.isEditingMenu();
	}

	public boolean isEditMode() {
		return sessionState != null && 
			sessionState.isEditMode() && 
			accessControlManager.hasAccess(CoreAction.EDIT_MAIN_MENU.toAction(), null);
	}

	private void executeActionFromMenuNameEditor(long menuItemId, String newName) throws DatabaseException {
			try {
				MenuItem menuItem = getMenuItem(menuItemId);
				menuItem.setName(newName);
				factory.commit();
			} catch (Exception e) {
				throw new DatabaseException("No pudimos cambiarle el nombre!!");
			}
	}

	private MenuItem getMenuItem(long id) {
		try {
			return factory.getMenuItemDAO().doRetrieve(id, false);
		} catch (Exception e) {
			return null;
		}
	}
	
}
