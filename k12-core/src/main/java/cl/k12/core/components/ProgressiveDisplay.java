/**
 * $Id: ProgressiveDisplay.java 2726 2011-01-17 17:28:56Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.ajax.MultiZoneUpdate;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;

/**
 * @author raul
 * 
 */
public class ProgressiveDisplay {

	/**
	 * The initial content to display until the real content arrives. Defaults
	 * to "Loading ..." and an Ajax activity icon.
	 */
	@SuppressWarnings("unused")
	@Parameter(defaultPrefix = BindingConstants.LITERAL, value = "block:initialBlock")
	@Property
	private Block initial;

	/**
	 * If provided, this is the event context, which will be provided via the
	 * {@link org.apache.tapestry5.EventConstants#PROGRESSIVE_DISPLAY event}.
	 */
	@SuppressWarnings("unused")
	@Parameter
	@Property
	private Object[] context;

	/**
	 * Name of a function on the client-side Tapestry.ElementEffect object that
	 * is invoked after the elements's body content has been updated. If not
	 * specified, then the basic "highlight" method is used, which performs a
	 * classic "yellow fade" to indicate to the user that and update has taken
	 * place.
	 */
	@SuppressWarnings("unused")
	@Parameter(defaultPrefix = BindingConstants.LITERAL, value = "show")
	@Property
	private String update;
	
	@InjectComponent
	private org.apache.tapestry5.corelib.components.ProgressiveDisplay progressiveDisplay;

	/**
	 * Returns the body of the ProgressiveDisplay, which is sometimes (in the
	 * context of a {@linkplain MultiZoneUpdate multi-zone update}) the content
	 * to be included.
	 * 
	 * @since 5.2.0
	 * @return body of component
	 */
	public Block getBody() {
		return progressiveDisplay.getBody();
	}

}
