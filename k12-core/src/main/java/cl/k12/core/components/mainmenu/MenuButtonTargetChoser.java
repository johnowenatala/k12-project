package cl.k12.core.components.mainmenu;

import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.chenillekit.tapestry.core.components.Hidden;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.MenuItem;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;

public class MenuButtonTargetChoser {

	public enum MenuTarget {
		RESOURCE, EXTERNAL_URL;
	}
	
	@Parameter
	@Property
	private MenuItem menuItem;
	
	@Inject
	private DAOFactory factory;
	
	@Component
	private Hidden selectedResourceInput;
	
	@Property
	private MenuTarget target;
	
	void setupRender() {
		target = (menuItem.getResourceId() != null && menuItem.getResourceId() > 0) ? MenuTarget.RESOURCE : MenuTarget.EXTERNAL_URL;
	}
	
	public boolean isTargetAResource() {
		return target == MenuTarget.RESOURCE;
	}
	
	public boolean isTargetAURL() {
		return target == MenuTarget.EXTERNAL_URL;
	}
	
	@Inject
	private AccessControlManager accessControlManager;
	
	void onSuccess() {
		try {
			switch (target) {
				case EXTERNAL_URL:
					accessControlManager.check(CoreAction.EDIT_MAIN_MENU_CHANGE_TARGET.toAction(), null, menuItem.getId(),menuItem.getExternalURL());
					menuItem.setResourceId(null);
					factory.commit();
					break;
				case RESOURCE:
					accessControlManager.check(CoreAction.EDIT_MAIN_MENU_CHANGE_TARGET.toAction(), null, menuItem.getId(),menuItem.getResourceId());
					menuItem.setExternalURL(null);
					factory.commit();
					break;
				default:
					break;
			}
		} catch (ActionCheckFailureException e) {
			//TODO manejar esta exception
			e.printStackTrace();
		}
	}
	
	public MenuTarget getResource() {
		return MenuTarget.RESOURCE;
	}
	
	public MenuTarget getExternal_URL() {
		return MenuTarget.EXTERNAL_URL;
	}
	
	public String getSelectedResourceHiddenId() {
		return selectedResourceInput.getClientId();
	}
	
	public Long getMenuItemResourceId() {
		return (menuItem.getResourceId() != null)?menuItem.getResourceId():0;
	}
	
	public void setMenuItemResourceId(Long resourceId) {
		menuItem.setResourceId(resourceId);
	}
	
	public String getMenuItemExternalURL() {
		return menuItem.getExternalURL();
	}
	
	public void setMenuItemExternalURL(String externalURL) {
		// Esto causa problemas cuando efectivamente uno quiere caracteres en mayúsculas (como identificadores en URL's)
		//externalURL = externalURL.toLowerCase();
		if(!externalURL.startsWith("http://") && !externalURL.startsWith("https://")) {
			externalURL = "http://" + externalURL;
		}
		menuItem.setExternalURL(externalURL);
	}
}
