package cl.k12.core.components;

import java.util.List;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.dom.Element;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.services.ResourceManager.ValidName;

/**
 * a "just in place" edit component that dont must emmbedded in a form.
 */
@Import(library = { "${tapestry.scriptaculous}/controls.js", "InPlaceEditor.js" })
@SupportsInformalParameters
public class InPlaceEditor implements ClientElement {
	
	public final static String SAVE_EVENT = "save";
	
	public final static String CSS_CLASS_NAME = "inPlaceEditorSpan";
	
	public class Align {
		public final static String CENTER = "center";
		public final static String LEFT = "left";
		public final static String RIGHT = "right";
	}
	
	/**
     * The id used to generate a page-unique client-side identifier for the component. If a
     * component renders multiple times, a suffix will be appended to the to id to ensure
     * uniqueness. The uniqued value may be accessed via the
     * {@link #getClientId() clientId property}.
     */
    @Parameter(value = "prop:componentResources.id", defaultPrefix = BindingConstants.LITERAL)
    private String clientId;
	
	/**
	 * The value to be read and updated. This is not necessarily a string, a
	 * translator may be provided to convert between client side and server side
	 * representations. If not bound, a default binding is made to a property of
	 * the container matching the component's id. If no such property exists,
	 * then you will see a runtime exception due to the unbound value parameter.
	 */
	@Parameter(required = true, principal = true)
	private String value;
	
	/**
	 * Puede tomar los valores de link, button o false.
	 */
	@Parameter(value = "link", required = false, defaultPrefix = BindingConstants.LITERAL)
	private String okControl;

	/**
	 * Puede tomar los valores de link, button o false.
	 */
	@Parameter(value = "link", required = false, defaultPrefix = BindingConstants.LITERAL)
	private String cancelControl;

	/**
	 * si se quieren o no poner imágenes en los controles de ok y cancel
	 */
	@Parameter(value = "true", required = false, defaultPrefix = BindingConstants.LITERAL)
	private boolean withImages;
	
	/**
	 * Size of the input text tag.
	 */
	@Parameter(value = "15", required = false, defaultPrefix = BindingConstants.LITERAL)
	private int size;
	
	
	@Parameter(value = Align.CENTER, defaultPrefix = BindingConstants.LITERAL)
	private String align;

	@Parameter(required = true, principal=true, defaultPrefix = BindingConstants.LITERAL)
	private String elementId;

	@Parameter(value="true")
	private boolean onlyNames;
	
	//TODO hacer q se genere con este ancho, para poder centrarlo y todo eso.
	@SuppressWarnings("unused")
	@Parameter(value="110")
	private int width;

	/**
	 * max. input length of the input text tag.
	 */
	// @Parameter(value = "20", required = false, defaultPrefix =
	// TapestryConstants.LITERAL_BINDING_PREFIX)
	// private String _maxlength;
	
	/**
     * The context for the link (optional parameter). This list of values will be converted into strings and included in
     * the URI.
     */
    @Parameter(required = false)
    private List<?> context;

	@Inject
	private ComponentResources resources;

	@Inject
	private Messages messages;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private Request request;
	
	private String assignedClientId;

	private Object[] contextArray;
	
	private JSONObject response;

	@Inject
	@Path("${core.images}/editImage.gif")
	private Asset editImage;

//	Binding defaultValue() {
//		
//		return createDefaultParameterBinding("value");
//	}

	void setupRender() {
		assignedClientId = javaScriptSupport.allocateClientId(clientId);
		contextArray = context == null ? new Object[0] : context.toArray();
	}

	void beginRender(MarkupWriter writer) {
		Element span = writer.element(resources.getElementName());
		resources.renderInformalParameters(writer);
		if(span.getAttribute("style") != null) {
			span.forceAttributes("style","position: relative; " + span.getAttribute("style"));
		} else {
			span.attribute("style", "position: relative;");
		}
		writer.element("span", "id", getClientId(),"class",CSS_CLASS_NAME);
		if (value != null && value.length() > 0)
			writer.write(value);
		else
			writer.writeRaw(messages.get("empty"));
	}

	void afterRender(MarkupWriter writer) {
		writer.end();
		writer.element("img", "id",getClientId() + "_edit","class","editIcon","style","display: none;","src",editImage.toClientURL(),"alt","Clic para Editar","title","Clic para Editar");
		writer.end();
		writer.end();
		Link link = resources.createEventLink(EventConstants.ACTION, contextArray);
		javaScriptSupport
				.addScript(
						"InPlaceEditors.add('%s','%s'," +
								"new Ajax.InPlaceEditor('%s', '%s', {rows: 1,okControl: '%s', cancelControl: '%s', cancelText: '%s', "
								+ "clickToEditText: '%s', savingText: '%s', okText: '%s',submitOnBlur: false, hoverClassName:'hoverClass',formClassName:'%s',highlightcolor:'',htmlResponse: true, size: %s, stripLoadedTextTags: true," +
										"externalControl: '%s'," +
										"externalControlOnly: true," +
										"onComplete: function(transport, element) {InPlaceEditors.handleResponse(transport, element, '%s')}," +
										"onLeaveHover: function(ipe) {" +
										"	if(ipe.options.highlightColor == '') return;" +
										"	ipe._effect = new Effect.Highlight(ipe.element, {" +
										"	startcolor: ipe.options.highlightColor, endcolor: ipe.options.highlightEndColor," +
										"	restorecolor: ipe._originalBackground, keepBackgroundImage: true" +
										"})}}));",
						elementId,
						value,
						getClientId(), 
						link.toURI(),
						okControl, 
						cancelControl, 
						withImages?" ":messages.get("cancelbutton"), 
						//_messages.get("title"),
						"",
						messages.get("saving"), 
						withImages?" ":messages.get("savebutton"),
						(Align.LEFT.equals(align)?"inplaceeditor-form-left":"inplaceeditor-form"),
						size,
						getClientId() + "_edit",
						getClientId());
//						elementId);
		if(withImages) {
			//TODO: solo aqui deberia ponerse los css de imagenes de fondo para los botones...
		}
	}

	JSONObject onAction(String value) {
		String valueText = request.getParameter("value");
		if (valueText == null)
			valueText = "";
		// revisamos que sólo tenga caracteres válidos para nombres
		if(onlyNames) {
			valueText = valueText.replaceAll("[^"+ValidName.allowedCharactersGroupRegex+"]", "");
		}
		response = new JSONObject();
		try {
			//si ocurre un error al procesar la info que llegó por este componente, se enviará una excepción.
			resources.triggerEvent(SAVE_EVENT, new Object[] { value, valueText }, null);
			
			if (valueText.length() == 0)
				valueText = messages.get("empty");
			
			response.put("success", true);
		} catch (Throwable e) {
			// si hubo algún problema al procesar la info que llegó se envia false
			response.put("success", false);
		}
		response.put("valueText", valueText);
		return response;
	}

	@Override
	public String getClientId() {
		return assignedClientId;
	}
}
