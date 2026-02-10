/**
 * $Id: ZoneInserter.java 2551 2010-12-09 18:15:28Z raul $
 */
package cl.k12.core.mixins;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.InitializationPriority;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * Modifies how a the content of a Tapestry Zone is updated. Allows content to
 * be inserted instead of just updating an element.
 */
@Import(library = "${core.js}/core.js")
public class ZoneInserter {

	/**
	 * Accepted insertion points are:
	 * <ul>
	 * <li>before (as element's previous sibling)</li>
	 * <li>after (as element's next sibling)</li>
	 * <li>top (as element's first child)</li>
	 * <li>bottom (as element's last child) [<b>default</b>]</li>
	 * </ul>
	 */
	@Parameter(defaultPrefix = BindingConstants.LITERAL, value = "bottom")
	private String insertion;

	@InjectContainer
	private Zone zone;

	@Inject
	private ComponentResources resources;

	@Inject
	private JavaScriptSupport javaScriptSupport;

	void afterRender() {

		final JSONObject specs = new JSONObject("zoneId", zone.getClientId());

		if (resources.isBound("insertion")) {
			specs.put("insertion", insertion);
		}

		javaScriptSupport.addInitializerCall(InitializationPriority.LATE, "zoneInserter", specs);
	}
}