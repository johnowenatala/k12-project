package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Transient;

@Entity
public class MenuItem {
	
	@Id
	@GeneratedValue
	private long id;
	
	@Basic(optional=false)
	private String name;

	private short sortOrder;
	
	private Long resourceId;
	
	private String externalURL;
	
	private boolean container;

	@OneToMany(cascade=CascadeType.ALL)
	@OrderBy("sortOrder ASC")
	private List<MenuItem> menuItems;
	
	@Transient
	public static MenuItem createNewMenuButton(String name, short sortOrder) {
		MenuItem menuItem = new MenuItem();
		menuItem.name = name;
		menuItem.sortOrder = sortOrder;
		menuItem.container = false;
		return menuItem;
	}
	
	@Transient
	public static MenuItem createNewMenuContainer(String name, short sortOrder) {
		MenuItem menuItem = new MenuItem();
		menuItem.name = name;
		menuItem.sortOrder = sortOrder;
		menuItem.container = true;
		menuItem.menuItems = new ArrayList<MenuItem>();
		return menuItem;
	}
	
	@Transient
	public static MenuItem createNewSubmenuButton(String name, short sortOrder) {
		//Atencion, en SitePopulator.createMenuItem se supone que hacen lo mismo
		return createNewMenuButton(name, sortOrder);
	}
	
	public long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public short getSortOrder() {
		return sortOrder;
	}

	public void setSortOrder(short sortOrder) {
		this.sortOrder = sortOrder;
	}

	public Long getResourceId() {
		return resourceId;
	}
	
	public void setResourceId(Long resourceId) {
		this.resourceId = resourceId;
	}

	public String getExternalURL() {
		return externalURL;
	}
	
	public void setExternalURL(String externalURL) {
		this.externalURL = externalURL;
	}
	
	public boolean isContainer() {
		return container;
	}

	public void setContainer(boolean container) {
		this.container = container;
	}

	public List<MenuItem> getMenuItems() {
		return menuItems;
	}
}
