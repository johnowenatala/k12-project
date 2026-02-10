/**
 * $Id: MultipleToggle.java 3246 2011-11-02 22:30:47Z raul $
 */
package cl.k12.core.components;

import java.util.List;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ComponentEventCallback;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.util.StringsUtils;

/**
 * @author raul
 * 
 */
@SupportsInformalParameters
public class MultipleToggle {

	public static final class MultipleToggleResponse {

		private RenderDecorator rd;

		@SuppressWarnings("rawtypes")
		private Enum newValue;

		public MultipleToggleResponse(RenderDecorator rd, @SuppressWarnings("rawtypes") Enum newValue) {
			this.rd = rd;
			this.newValue = newValue;
		}

		@SuppressWarnings("rawtypes")
		public Enum getNewValue() {
			return newValue;
		}

		public RenderDecorator getRd() {
			return rd;
		}

		public void setNewValue(@SuppressWarnings("rawtypes") Enum newValue) {
			this.newValue = newValue;
		}

		public void setRd(RenderDecorator rd) {
			this.rd = rd;
		}
	}

	private static final String BASE_OPTION_CSS_CLASS = "dialogButton";

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private ComponentResources componentResources;

	/**
	 * <div style="left:510px; margin-top:-14px;" class="menuDialog"> <div
	 * class="menuDialogContent"> <a title="Publicar noticia"
	 * class="dialogButton newsPosted" onclick="" shape="rect"
	 * href="#">Publicar</a> <a title="Destacar noticia"
	 * class="dialogButton newsLeading" onclick="" shape="rect"
	 * href="#">Destacar</a> <a title="Ocultar noticia"
	 * class="dialogButton newsHide" onclick="" shape="rect"
	 * href="#">Ocultar</a> </div> </div>
	 */

	@SuppressWarnings("rawtypes")
	@Parameter(allowNull = false, required = true)
	private Enum value;

	@Parameter
	private List<Object> context;

	@Parameter
	private Messages enumMessages;

	private Object[] baseContext;

	@SuppressWarnings("rawtypes")
	@Property
	private Enum currentValue;

	@Property(write = false)
	private String dialogClientId;

	@SuppressWarnings("rawtypes")
	private Class<? extends Enum> valueEnum;

	void setupRender() {
		baseContext = context == null ? new Object[0] : context.toArray();
		lookupValueType();
		if (enumMessages == null) {
			enumMessages = componentResources.getContainerMessages();
		}
		dialogClientId = javaScriptSupport.allocateClientId("menuDialog");
	}

	void afterRender() {
		javaScriptSupport.addInitializerCall("multiToggle",
				new JSONObject("menuDialogId", dialogClientId, "initialValue", StringsUtils.enumValueToIdentifier(value.toString())));
	}

	RenderDecorator onAction(Object... context) {
		final RenderDecorator[] rdHolder = new RenderDecorator[1];
		componentResources.triggerEvent("valueToggled", context, new ComponentEventCallback<MultipleToggleResponse>() {

			@Override
			public boolean handleResult(MultipleToggleResponse result) {
				RenderDecorator rd = result.getRd();
				if (rd == null) {
					rd = new RenderDecorator();
				}
				@SuppressWarnings("rawtypes")
				Enum newValue = result.getNewValue();
				if (newValue != null) {
					// si newValue es null, es considerado error, por lo que no
					// se envía nada asociado a esta key en la respuesta
					rd.addCustomValue("newValue", value != null ? StringsUtils.enumValueToIdentifier(value.toString()) : null);
				}
				rdHolder[0] = rd;
				return true;
			}

		});
		return rdHolder[0];
	}

	@SuppressWarnings("rawtypes")
	@Cached
	public Enum[] getEnumValues() {
		return valueEnum.getEnumConstants();
	}

	public String getTitle() {
		return componentResources.getInformalParameter("title", String.class);
	}

	public String getExtraCSSClasses() {
		String cssClass = componentResources.getInformalParameter("class", String.class);
		String optionCSSClass = StringsUtils.enumValueToIdentifier(value.toString());
		return StringUtils.join(new String[] { cssClass, optionCSSClass }, " ");
	}

	public String getCurrentValueText() {
		return enumMessages.get(currentValue.name());
	}

	public String getCurrentValueCSSClass() {
		String cssClass = BASE_OPTION_CSS_CLASS + " " + StringsUtils.enumValueToIdentifier(currentValue.name());
		if (currentValue.equals(value)) {
			cssClass += " selected";
		}
		return cssClass;
	}

	public String getCurrentValueTitle() {
		return enumMessages.get(currentValue.name() + "-title");
	}

	public Object[] getContextList() {
		return ArrayUtils.add(baseContext, currentValue);
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	private void lookupValueType() {
		if (valueEnum == null) {
			Class clazz = componentResources.getBoundType("value");
			if (clazz != null) {
				valueEnum = clazz;
			} else {
				throw new RuntimeException("Only for enum fields!");
			}
		}
	}

}
