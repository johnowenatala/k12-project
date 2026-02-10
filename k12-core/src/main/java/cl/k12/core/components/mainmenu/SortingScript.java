package cl.k12.core.components.mainmenu;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

public class SortingScript {
	
	@Parameter(required=true,allowNull=false,defaultPrefix=BindingConstants.LITERAL)
	private String containerId;
	
	@Parameter(value="div",defaultPrefix=BindingConstants.LITERAL)
	private String element;
	
	@Parameter(value="dragMenu",defaultPrefix=BindingConstants.LITERAL)
	private String onlyCSSClass;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private ComponentResources resources;
	
	boolean beforeRenderBody() {
		return false;
	}
	
	void afterRender() {
		Link updatesortLink = resources.createEventLink("updateSortOrder");
		javaScriptSupport.addScript("Sortable.create('%s',{tag:'%s',only: '%s',onUpdate:function(container) {" +
				"	new Ajax.Request('%s',{postBody:Sortable.serialize(container,{name:'newMenuOrder'})});" +
				"}});",
				containerId,
				element,
				onlyCSSClass,
				updatesortLink.toURI());
	}
}
