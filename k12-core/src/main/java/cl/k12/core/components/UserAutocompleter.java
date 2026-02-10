package cl.k12.core.components;

import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentEventCallback;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.ContentType;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Events;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.corelib.base.AbstractTextField;
import org.apache.tapestry5.internal.util.Holder;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.services.TypeCoercer;
import org.apache.tapestry5.json.JSONArray;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.MarkupWriterFactory;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.ResponseRenderer;
import org.apache.tapestry5.services.ValueEncoderSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.apache.tapestry5.util.TextStreamResponse;

import cl.k12.core.model.entities.User;

@Import( library = { "${tapestry.scriptaculous}/controls.js", "${core.js}/core.js" })
@Events(EventConstants.PROVIDE_COMPLETIONS)
public class UserAutocompleter extends AbstractTextField {
	static final String EVENT_NAME = "autocomplete";

	private static final String PARAM_NAME = "t:input";

	/**
	 * Overwrites the default minimum characters to trigger a server round trip
	 * (the default is 1).
	 */
	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private int minChars;

	/**
	 * Overrides the default check frequency for determining whether to send a
	 * server request. The default is .4 seconds.
	 */
	@Parameter(defaultPrefix = BindingConstants.LITERAL)
	private double frequency;
	
	@Parameter(defaultPrefix = BindingConstants.LITERAL, value = "false")
	private boolean multipleUsers;

	@Inject
	private ComponentResources resources;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private Request request;

	@Inject
	private TypeCoercer coercer;

	@Inject
	private MarkupWriterFactory factory;

	@Inject
	private ResponseRenderer responseRenderer;

	@Inject
	private ValueEncoderSource valueEncoderSource;

	private JSONArray startUsers;

	@Override
	protected void writeFieldTag(MarkupWriter writer, String value) {

		writer.element("div", "class", "uac-falseAutocompleteInput");
		writer.element("span", "class", "uac-auxiliarInputContainer");

		String id = getClientId();

		String otherInputId = id + ":otherInput";

		writer.element("input", "id", otherInputId, "class", "uac-auxiliarInput");
		writer.end(); // input
		writer.element("span", "class", "uac-widthExpander");
		writer.end();
		writer.end(); // span
		writer.element("span", "class", "uac-realInput");

		writer.element("input", "type", "text", "name", getControlName(), "id", getClientId(), "value", value, "size",
				getWidth());

		startUsers = new JSONArray();

		ValueEncoder<User> userEncoder = valueEncoderSource.getValueEncoder(User.class);

		if (value != null) {
			String[] userIds = value.split(",");
			for (String userId : userIds) {
				User user = userEncoder.toValue(userId);
				if (user == null) {
					continue;
				}
				JSONObject userJSON = new JSONObject();
				userJSON.put("userId", user.getId());
				userJSON.put("completeName", user.getCompleteName());
				startUsers.put(userJSON);
			}
		}
	}

	final void afterRender(MarkupWriter writer) {
		writer.end(); // input
		String id = getClientId();

		String menuId = id + ":menu";
		String loaderId = id + ":loader";
		String otherInputId = id + ":otherInput";

		writer.end(); // span uac-realInput

		writer.element("div", "id", menuId, "class", "uac-usersListContainer", "style", "display: none;");
		writer.end();
		
		writer.element("div", "id", loaderId, "class", "inPlaceLoading", "style", "display: none;", "title", "Cargando");
		writer.end();

		writer.end(); // div falseAutocompleteInput

		Link link = resources.createEventLink(EVENT_NAME);

		JSONObject config = new JSONObject();
		config.put("paramName", PARAM_NAME);
		config.put("indicator", loaderId);

		if (resources.isBound("minChars"))
			config.put("minChars", minChars);
		if (resources.isBound("frequency"))
			config.put("frequency", frequency);

		config.put("multipleUsers", multipleUsers);
		
		// Let subclasses do more.
		configure(config);

		javaScriptSupport.addInitializerCall("userAutocompleter", 
				new JSONObject("inputId", otherInputId, "menuId", menuId, "url", link.toURI()).put("config", config).put("users", startUsers));
	}

	@SuppressWarnings("unchecked")
	Object onAutocomplete() {
		String input = request.getParameter(PARAM_NAME);
		final Holder<List> matchesHolder = Holder.create();

		// Default it to an empty list.

		matchesHolder.put(Collections.emptyList());

		ComponentEventCallback callback = new ComponentEventCallback() {
			public boolean handleResult(Object result) {
				List matches = coercer.coerce(result, List.class);
				matchesHolder.put(matches);

				return true;
			}
		};

		resources.triggerEvent(EventConstants.PROVIDE_COMPLETIONS, new Object[] { input }, callback);

		ContentType contentType = responseRenderer.findContentType(this);

		MarkupWriter writer = factory.newPartialMarkupWriter(contentType);

		generateResponseMarkup(writer, matchesHolder.get());

		return new TextStreamResponse(contentType.toString(), writer.toString());
	}

	/**
	 * Invoked to allow subclasses to further configure the parameters passed to
	 * the JavaScript Ajax.Autocompleter options. The values minChars, frequency
	 * and tokens my be pre-configured. Subclasses may override this method to
	 * configure additional features of the Ajax.Autocompleter.
	 * <p/>
	 * <p/>
	 * This implementation does nothing.
	 * 
	 * @param config
	 *            parameters object
	 */
	protected void configure(JSONObject config) {
	}

	/**
	 * Generates the markup response that will be returned to the client; this
	 * should be an &lt;ul&gt; element with nested &lt;li&gt; elements.
	 * Subclasses may override this to produce more involved markup (including
	 * images and CSS class attributes).
	 * 
	 * @param writer
	 *            to write the list to
	 * @param matches
	 *            list of matching objects, each should be converted to a string
	 */
	@SuppressWarnings("unchecked")
	protected void generateResponseMarkup(MarkupWriter writer, List matches) {
		List<User> userMatches = (List<User>) matches;
		writer.element("ul", "class", "uac-usersList");

		for (User u : userMatches) {
			writer.element("li");
			writer.element("a", "href", "javascript:void(0)");
			writer.element("span", "class", "uac-completeName");
			writer.writeRaw(u.getCompleteName());
			writer.end();
			writer.element("small");
			writer.writeRaw("(");
			writer.element("span", "class", "uac-username");
			writer.writeRaw(u.getUsername());
			writer.end();
			writer.writeRaw(")");
			writer.end();
			writer.element("span", "class", "uac-userId");
			writer.writeRaw(String.valueOf(u.getId()));
			writer.end();
			writer.end();
			writer.end();
		}

		writer.end(); // ul
	}
}
