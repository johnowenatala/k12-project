/**
 * $Id: LinkHelper.java 2851 2011-03-22 18:35:01Z john $
 */
package cl.k12.sitecreator.model;

import cl.k12.core.model.entities.Resource;

/**
 * @author john
 *
 */
public final class LinkHelper {
	private String name;
	private String fullPath;
	/**
	 * 
	 * @param name
	 * @param fullPath
	 */
	public LinkHelper(String name, String fullPath) {
		this.name = name;
		this.fullPath = fullPath;
	}
	public LinkHelper(Resource resource) {
		this(resource.getName(),resource);
	}
	public LinkHelper(String name, Resource resource) {
		this.name = name;
		this.fullPath = String.valueOf(resource.getId());
	}
	public String getName() {
		return name;
	}
	public String getFullPath() {
		return fullPath;
	}

}
