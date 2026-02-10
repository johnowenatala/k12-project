package cl.k12.core.components;

import org.apache.tapestry5.annotations.Parameter;

import cl.k12.core.model.entities.Site;

public class SitePrinter {

	@Parameter(allowNull = false, required = true)
	private Site site;

	public String getSiteHostname() {
		if (site.getHostnames() != null && site.getHostnames().length > 0 && site.getHostnames()[0] != null)
			return site.getHostnames()[0];
		return "";
	}

	public String getSiteName() {
		return site.getName();
	}

	public String getMoreInfo() {
		return getSiteName() + "<br />" + getSiteHostname();
	}

}
