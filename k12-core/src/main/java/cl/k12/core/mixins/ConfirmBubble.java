/**
 * $Id: ConfirmBubble.java 3134 2011-07-21 22:18:00Z raul $
 */
package cl.k12.core.mixins;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.InitializationPriority;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * @author raul
 *
 */
public class ConfirmBubble {
	
    @InjectContainer
    private ClientElement container;

    @Parameter(value = "message:confirm-message", defaultPrefix = BindingConstants.LITERAL)
    private String message;

    @Environmental
    private JavaScriptSupport javascriptSupport;

    void afterRender()
    {
        JSONObject spec = new JSONObject("clientId", container.getClientId(), "message", message);

        // Late, to overwrite other event handlers
        javascriptSupport.addInitializerCall(InitializationPriority.LATE, "confirmBubble", spec);
    }
	
}
