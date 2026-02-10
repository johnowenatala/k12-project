/**
 * $Id: JavaScriptButton.java 2448 2010-10-25 17:27:28Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * 
 */
@SupportsInformalParameters
public class JavaScriptButton {

	@Parameter
	private boolean disabled = false;
	
	@Parameter(allowNull=false, defaultPrefix=BindingConstants.LITERAL)
	private String code;
	
	/**
     * If bound, then the id attribute of the rendered element will be this exact value. If not bound, then a unique id
     * is generated for the element.
     */
    @Parameter(name = "id", defaultPrefix = BindingConstants.LITERAL)
    private String idParameter;
	
	private String clientId;
	
	@Inject
	private ComponentResources resources;
	
	@Inject
	private JavaScriptSupport javaScriptSupport;

	void beginRender(MarkupWriter writer) {
		if (isDisabled()) {
			return;
		}
		clientId = resources.isBound("id") ? idParameter : javaScriptSupport.allocateClientId(resources);
		
		writer.element("a", "href", "javascript:void(0)", "class", "button", "id", clientId);
		resources.renderInformalParameters(writer);
		
		writer.element("span", "class", "button");
		
		String cssClass = resources.getInformalParameter("class", String.class);
		if (cssClass != null) {
			cssClass = "buttonImg " + cssClass;
		} else {
			cssClass = "buttonImg";
		}
		writer.element("span", "class", cssClass);
		writer.end();
		writer.element("span", "class", "innerButton");
	}

	void afterRender(MarkupWriter writer) {
		if (isDisabled()) {
			return;
		}
		writer.end();
		writer.end();

		writer.end(); // <a>
		if (code != null && !code.isEmpty()) {
			javaScriptSupport.addScript("$('%s').observe('click', function(event){%s; Event.stop(event);});", clientId, code);
		}
	}

	private boolean isDisabled() {
		return disabled;
	}

}
