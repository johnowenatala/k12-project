package cl.k12.core.mixins;

import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * Mixin para atacharlo a una Zona, que incluirá código Javascript para manejar eventos antes/después del llamado ajax y actualización de una Zona.
 * El nombre del evento está aún por determinarse.
 * @author raul
 *
 */
public class ZoneAjaxIndicator {

	@InjectContainer
	private Zone zone;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	void afterRender(MarkupWriter writer) {
//		javaScriptSupport.addScript("$('%s').observe('jaja:jojo', function(){alert('jjjj');});", zone.getClientId());
		
	}
}
