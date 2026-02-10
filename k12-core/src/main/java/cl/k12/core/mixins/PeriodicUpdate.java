/**
 * $Id: PeriodicUpdate.java 2551 2010-12-09 18:15:28Z raul $
 */
package cl.k12.core.mixins;

import org.apache.commons.lang.ArrayUtils;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.InitializationPriority;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * Enables a zone to be periodically refreshed with the response from the given
 * event.
 */
@Import(library = "${core.js}/periodicUpdate.js")
public class PeriodicUpdate {

	/**
	 * The name of the event to call to update the zone.
	 */
	@Parameter(required = true, defaultPrefix = BindingConstants.LITERAL)
	private String event;

	/**
	 * The context for the triggered event. The clientId of the containing zone
	 * is always added as the final context item.
	 */
	@Parameter("defaultContext")
	private Object[] context;

	/**
	 * How long, in seconds, to wait between the end of one request and the
	 * beginning of the next.
	 */
	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private int period;

	@InjectContainer
	private Zone zone;

	@Inject
	private ComponentResources resources;

	@Inject
	private JavaScriptSupport javaScriptSupport;

	public Object[] getDefaultContext() {
		return new Object[0];
	}

	void afterRender() {

		final JSONObject specs = new JSONObject("zoneId", zone.getClientId());

		final Object[] newContext = ArrayUtils.add(context, zone.getClientId());

		final Link link = resources.createEventLink(event, newContext);

		if (resources.isBound("period")) {
			specs.put("period", period);
		}
		
		specs.put("url", link.toURI());

		javaScriptSupport.addInitializerCall(InitializationPriority.LATE, "periodicUpdater", specs);
	}
}