/**
 * $Id: Sharer.java 2740 2011-01-20 19:59:36Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.services.ThreadLocale;
import org.apache.tapestry5.services.BaseURLSource;
import org.apache.tapestry5.services.Request;

/**
 * @author raul
 * 
 */
@SupportsInformalParameters
public class Sharer {

	@SuppressWarnings("unused")
	@Parameter(value = "true")
	@Property(write = false)
	private boolean twitter;

	@SuppressWarnings("unused")
	@Parameter(value = "true")
	@Property(write = false)
	private boolean facebook;

	@Inject
	private BaseURLSource baseURLSource;
	
	@Inject
	private ThreadLocale threadLocale;
	
	@Inject
	private Request request;

	@Inject
	private ComponentResources resources;
	
	void beginRender(MarkupWriter writer) {
		writer.element("div", "class", "sharer");
		resources.renderInformalParameters(writer);
	}
	
	void afterRender(MarkupWriter writer) {
		writer.end();
	}
	
	public String getLocale() {
		return threadLocale.getLocale().getLanguage();
	}
	
	@Cached
	public String getURLToShare() {
		String base = baseURLSource.getBaseURL(false) + request.getContextPath();
		String sep = base.contains("?") ? "&" : "?";
		StringBuilder builder = new StringBuilder(base);
		for (String paramName : request.getParameterNames()) {
			builder.append(paramName);
			builder.append(request.getParameter(paramName));
			builder.append(sep);
			sep = "&";
		}
		return builder.toString();
	}
}
