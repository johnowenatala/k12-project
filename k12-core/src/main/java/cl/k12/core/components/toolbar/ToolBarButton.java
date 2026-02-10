package cl.k12.core.components.toolbar;

import static org.apache.tapestry5.BindingConstants.LITERAL;

import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.BeforeRenderBody;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

@SupportsInformalParameters
public class ToolBarButton implements ClientElement{
	
	@Parameter(defaultPrefix=LITERAL)
	private String clientId;
	
	@Parameter(defaultPrefix=LITERAL)
	private String text;
	
	@Parameter(defaultPrefix=LITERAL)
	private String title;
	
	@Parameter(defaultPrefix=LITERAL)
	private String onclick;
	
	@Parameter(defaultPrefix=LITERAL,value="button")
	private String type;

	@Parameter("false")
	private boolean disabled;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	@Inject
	private ComponentResources resources;
	
	private String allocatedClientId;
	
	@BeforeRenderBody
	boolean nobody() {
		return false;
	}
	
	void afterRender() {
		javaScriptSupport.addScript("ToolBar.initButton('%s',function() {%s },%b);", getClientId(),onclick,disabled);
	}
	
	public String getClientId() {
		if (allocatedClientId == null) {
			if(clientId != null) {
				allocatedClientId = javaScriptSupport.allocateClientId(clientId);				
			} else {
				allocatedClientId = javaScriptSupport.allocateClientId(resources);				
			}
		}
		return allocatedClientId;
	}
	
	public String getText() {
		return text;
	}
	public String getTitle() {
		return title;
	}
	public String getOnclick() {
		return onclick;
	}
	public String getType() {
		return type;
	}
	public boolean isDisabled() {
		return disabled;
	}
}
