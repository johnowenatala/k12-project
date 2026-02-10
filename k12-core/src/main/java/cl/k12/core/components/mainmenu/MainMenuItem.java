package cl.k12.core.components.mainmenu;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.components.InPlaceEditor;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.MenuItem;

public class MainMenuItem {

	@Parameter(allowNull=false,principal=true,required=true)
	@Property
	private MenuItem menuItem;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	@Property(write=false)
	private UserSessionState sessionState;

	@SuppressWarnings("unused")
	@Component(parameters = {"value=menuItem.name", "context=menuItem.id", "size=10", "elementId=prop:menuItemNameEditorId"})
	private InPlaceEditor menuItemNameEditor;
	
	@Property
	private String nameEditorIdPrefix = "menu_";
	
	public String getMenuItemNameEditorId() {
		return nameEditorIdPrefix + menuItem.getId();
	}

	@SuppressWarnings("unused")
	@Component(parameters = {"value=currentSubmenuItem.name", "context=currentSubmenuItem.id", "size=10", "elementId=prop:currentSubmenuItem.id"})
	private InPlaceEditor submenuItemNameEditor;

	@Property
	private MenuItem currentSubmenuItem;
	
	public Long[] getCurrentSubmenuItemContext() {
		return new Long[]{currentSubmenuItem.getId(),menuItem.getId()};
	}

	void afterRender(MarkupWriter writer) {
		if(sessionState.isEditingMenu()) {
			javaScriptSupport.addScript("new RolloverMenu($('change_%s'),$('menuDialog_%s'));", menuItem.getId(), menuItem.getId());
			if(menuItem.isContainer() && menuItem.getMenuItems() != null) {
				for(MenuItem subMenuItem : menuItem.getMenuItems()) {
					javaScriptSupport.addScript("new RolloverMenu($('change_%s'),$('submenuDialog_%s'));", subMenuItem.getId(), subMenuItem.getId());
				}
			}
		}
	}
	
	@Inject
	private ComponentResources resources;
	
	public String getMenuItemShowTargetLink() {
		return resources.createEventLink("showTargetDialog",menuItem.getId()).toURI();
	}
}
