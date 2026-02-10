/**
 * $Id: ZoneUpdater.java 2458 2010-11-02 20:18:19Z raul $
 */
package cl.k12.core.mixins;

import org.apache.commons.lang.ArrayUtils;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

@Import( library = "${core.js}/zoneUpdater.js")
public class ZoneUpdater {

	public static final String PLACEHOLDER = "XXX";

	@Inject
	private ComponentResources resources;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private String clientEvent;

	@Parameter(defaultPrefix = BindingConstants.LITERAL, required = true)
	private String event;

	@InjectContainer
	private ClientElement element;

	@Parameter
	private Object[] context;

	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	// To enable popups to fire events on this document, enter "document" here.
	private String listeningElement;

	@Parameter(defaultPrefix = BindingConstants.LITERAL, required = true)
	private String zone;

	protected Link createLink(Object[] context) {

		if (context == null) {

			context = new Object[1];

		}

		context = ArrayUtils.add(context, PLACEHOLDER); // To be replaced by
														// javascript

		return resources.createEventLink(event, context);

	}

	void afterRender() {

		String link = createLink(context).toURI();

		String elementId = element.getClientId();

		if (clientEvent == null) {

			clientEvent = event;

		}

		if (listeningElement == null) {

			listeningElement = "$('" + elementId + "')";

		}

		javaScriptSupport.addScript("new ZoneUpdater('%s', %s, '%s', '%s', '%s', '%s')", elementId, listeningElement, clientEvent, link, zone,
				PLACEHOLDER);

	}

}
