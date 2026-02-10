package cl.k12.core.components;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.corelib.base.AbstractTextField;
import org.apache.tapestry5.dom.Element;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.EditorType;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.UserSessionStateSource;

@Import( library = {"${core.tinymce}/tiny_mce.js", "${core.js}/tinyMCEConfigs.js"})
public class RichTextEditor extends AbstractTextField {

	@Parameter(defaultPrefix=BindingConstants.LITERAL)
	private boolean useSiteCSS = true;
	
	@Parameter(allowNull=false,defaultPrefix=BindingConstants.LITERAL)
	private EditorType editorType;
	
	@Parameter(defaultPrefix=BindingConstants.PROP)
	private Resource resource;

	@Inject
	private ComponentResources resources;
	
	@Inject
	@Path("generated:css/skin.css")
	private Asset skinCSS;
	
	@Inject
	@Path("${core.css}/core.css")
	private Asset coreCSS;

	@Inject
	private UserSessionStateSource userSessionStateSource;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Override
	protected void writeFieldTag(MarkupWriter writer, String value) {
		Element textarea = writer.element("textarea");
		textarea.attribute("name", getControlName());
		textarea.attribute("id", getClientId());
		if (value != null) {
			writer.writeRaw(value);
		}
	}

	void afterRender(MarkupWriter writer) {
		writer.end();
		
		if (!resources.isBound("editorType")) {
			editorType = EditorType.FULL;
		}
		JSONObject spec = new JSONObject();
		
		JSONObject extraOptions = new JSONObject();
		if (useSiteCSS) {
			extraOptions.put("content_css", skinCSS.toClientURL() + "," + coreCSS.toClientURL());
		}
		
		// si es usuario avanzado, activamos lo avanzado del editor
		if (userSessionStateSource.getCurrentUser().isAdvanced()) {
			spec.put("advancedUser", true);
		}
		spec.put("elementId", getClientId());
		spec.put("type", editorType.toString().toLowerCase());
		spec.put("options", extraOptions);
		if(resources.isBound("resource") && resource != null) {
			spec.put("resourceId", resource.getId());
		}
		javaScriptSupport.addInitializerCall("tinyMCE", spec);
		
	}

}
