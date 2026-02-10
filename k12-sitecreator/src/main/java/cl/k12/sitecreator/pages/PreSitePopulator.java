package cl.k12.sitecreator.pages;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.chenillekit.hibernate.utils.QueryParameter;

import cl.k12.core.model.entities.Site;
import cl.k12.core.services.DAOFactory;

public class PreSitePopulator {

	@Property
	private String hostname;
	
	@Inject
	private DAOFactory factory;
	
	private List<String> hostnames;

	@SessionState
	private Map<String,String[]> filteredHostnames = new HashMap<String, String[]>();
	
	void onActivate() {
		hostnames = new ArrayList<String>();
		List<Site> sites = factory.getSiteDAO().findAll();
		for (Site site : sites) {
			hostnames.add(site.getHostnames()[0]);
		}
	}
	
	synchronized String[] onProvideCompletionsFromHostname(String input) {
		if (!filteredHostnames.containsKey(input)) {
			List<String> localFilteredHostnames = new ArrayList<String>();
			for (String hostname : hostnames) {
				if (hostname.startsWith(input)) {
					localFilteredHostnames.add(hostname);
				}
			}
			filteredHostnames.put(input, localFilteredHostnames.toArray(new String[0]));
		}
		return filteredHostnames.get(input);
	}
	
	@Component
	private Form form;
	
	void onValidateForm() {
		Site s = factory.getSiteDAO().findByHostname(hostname);
		if (s == null) {
			form.recordError("Hostname no encontrado");
		}
	}
	
	@Inject
	private PageRenderLinkSource linkSource;
	
	Object onSuccess() {
		return linkSource.createPageRenderLinkWithContext(SitePopulator.class, hostname);
	}
}
