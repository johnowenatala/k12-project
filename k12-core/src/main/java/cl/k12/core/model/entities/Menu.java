package cl.k12.core.model.entities;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

@Entity
public class Menu {
	
	@Id
	@GeneratedValue
	private long id;
	
	@OneToMany(cascade=CascadeType.ALL)
	@OrderBy("sortOrder ASC")
	private List<MenuItem> menuItems;
	
	public Menu() {
	}
	public Menu(List<MenuItem> items) {
		menuItems = items;
	}
	
	public long getId() {
		return id;
	}
	
	public List<MenuItem> getMenuItems() {
		return menuItems;
	}
}
