/**
 * $Id: SlidingFieldset.java 2731 2011-01-17 21:55:37Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * @author raul
 * 
 */
public class SlidingFieldset {

	@Parameter(value = "false")
	private boolean closed;

	/**
	 * The id used to generate a page-unique client-side identifier for the
	 * component. If a component renders multiple times, a suffix will be
	 * appended to the to id to ensure uniqueness. The uniqued value may be
	 * accessed via the {@link #getClientId() clientId property}.
	 */
	@Parameter(value = "prop:componentResources.id", defaultPrefix = BindingConstants.LITERAL)
	private String clientId;

	private String assignedClientId;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private ComponentResources resources;

	void setupRender() {
		assignedClientId = javaScriptSupport.allocateClientId(clientId);
	}

	void beginRender(MarkupWriter writer) {
		writer.element("fieldset", "id", getClientId(), "class", "slidingFieldset");
		resources.renderInformalParameters(writer);
	}

	void afterRender(MarkupWriter writer) {
		writer.end();
		JSONObject specs = new JSONObject("elementId", getClientId());
		if (closed) {
			specs.put("closed", true);
		}
		javaScriptSupport.addInitializerCall("slidingFieldset", specs);
	}

	public String getClientId() {
		return assignedClientId;
	}

}
