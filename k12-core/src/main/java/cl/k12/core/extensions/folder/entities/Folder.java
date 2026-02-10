package cl.k12.core.extensions.folder.entities;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

import cl.k12.core.exceptions.ResourceNameAlreadyPresentException;
import cl.k12.core.model.entities.Resource;

/**
 * Folder resource
 * @version 1.0
 */
@Entity
public class Folder extends Resource {

	// @OneToMany(mappedBy="masterResource")
	// @MapKey(name="version")
	// private Map<ResourceVersion,Resource> resources;
	
	@OneToMany(mappedBy = "parent", targetEntity = Resource.class, cascade = {
			CascadeType.PERSIST, CascadeType.REMOVE }, fetch = FetchType.LAZY)
	@OrderBy("name ASC")
	private Set<Resource> children;

	public Folder() {
		this.children = new HashSet<Resource>();
	}
	
	public Set<Resource> children() {
		synchronized (this) {
			return Collections.unmodifiableSet(children);
		}
	}

	public Resource getChild(String name) {
		if (name != null) {
			synchronized (this) {
				for (Resource resource : children) {
					if (name.equalsIgnoreCase(resource.getName())) {
						return resource;
					}
				}
			}
		}
		return null;
	}

	public void add(Resource resource)
			throws ResourceNameAlreadyPresentException {
		synchronized (this) {
			Resource owned = getChild(resource.getName());
			if (owned != null && !owned.equals(resource)) {
				throw new ResourceNameAlreadyPresentException(resource
						.getName());
			}
			children.add(resource);
		}
	}

	public boolean hasChild(String name) {
		return getChild(name) != null;
	}

	public boolean hasChild(Resource resource) {
		synchronized (this) {
			return children.contains(resource);
		}
	}

	public void remove(Resource resource) {
		synchronized (this) {
			children.remove(resource);
		}
	}

	public void remove(String name) {
		synchronized (this) {
			Resource resource = getChild(name);
			if (resource != null) {
				remove(resource);
			}
		}
	}

	@Override
	public boolean isVersioned() {
		return false;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		Folder other = (Folder)super.clone();
		other.children = new HashSet<Resource>();
		for (Resource child : children) {
			other.children.add((Resource)child.clone());
		}
		return other;
	}
	
}
