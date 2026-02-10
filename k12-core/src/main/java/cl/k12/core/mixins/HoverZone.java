/**
 * $Id: HoverZone.java 2673 2011-01-10 19:08:32Z raul $
 */
package cl.k12.core.mixins;

import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.annotations.BindParameter;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * @author raul
 * Provoca el efecto que al estar en hover en el botón al que es atachado, se le agregue oscurecimiento a la zona asociada
 * al botón.
 * Puede ser atachado a cualquier {@link ClientElement} que tenga un parámetro llamado "zone". Si no lo tiene,
 * se caerá.
 * 
 */
public class HoverZone {

    @BindParameter
    private String zone;
    
    @Inject
    private JavaScriptSupport javaScriptSupport;
    
    @InjectContainer
    private ClientElement button;
    
    void afterRender() {
		if (zone != null) {
			javaScriptSupport.addInitializerCall("hoverZone", new JSONObject("buttonId", ((ClientElement)button).getClientId(), "zoneId", zone));
		}
    }
    
}
