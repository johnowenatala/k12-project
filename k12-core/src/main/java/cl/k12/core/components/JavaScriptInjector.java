package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.corelib.mixins.RenderNotification;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONArray;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.slf4j.Logger;

import cl.k12.core.resultprocessors.JavaScriptOnlyUpdate;
import cl.k12.core.services.FeedbackMessagesSupport;

/**
 * @deprecated prefiere el uso de {@link FeedbackMessagesSupport} y {@link RenderNotification} con el cuidado de considerar redirect after post
 */
@Deprecated
public class JavaScriptInjector {

	@Parameter(defaultPrefix=BindingConstants.LITERAL)
	private String script;
	
	private JavaScriptOnlyUpdate javaScriptUpdates;

	@Persist(PersistenceConstants.FLASH)
	private JavaScriptOnlyUpdate persistedJavaScriptUpdates;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private Request request;

	public JavaScriptOnlyUpdate getSavingItems() {
		if (request.isXHR()) {
			if (javaScriptUpdates == null) {
				javaScriptUpdates = new JavaScriptOnlyUpdate();
			}
			return javaScriptUpdates;
		} else {
			if (persistedJavaScriptUpdates == null) {
				persistedJavaScriptUpdates = new JavaScriptOnlyUpdate();
			}
			return persistedJavaScriptUpdates;
		}
	}

	private JavaScriptOnlyUpdate getSavingItemsWithoutCreate() {
		if (request.isXHR()) {
			return javaScriptUpdates;
		} else {
			return persistedJavaScriptUpdates;
		}
	}

	boolean beginRender() {
		if(script != null && !script.isEmpty()) {
			getSavingItems().addScript(script);
		}
		return false;
	}

	void afterRender() {
		JavaScriptOnlyUpdate jsUpdate = getSavingItemsWithoutCreate();
		
		try {
			if (jsUpdate != null) {
				JSONObject jsonResult = jsUpdate.getJSONResult();
				javaScriptSupport.addScript(jsonResult.getString("script"));
				if(jsonResult.has("scripts")) {
					JSONArray scripts = jsonResult.getJSONArray("scripts");
					for(int i = 0; i< scripts.length(); i++) {
						javaScriptSupport.importJavaScriptLibrary(scripts.getString(i));
					}
				}
			}
		} catch (RuntimeException e) {
			// No se hace nada si no se pasaron los parámetros correctamente... esto no debería pasar.
			logger.error("ERROR que no debería pasar: parámetros incorrectos pasados a un JavaScriptOnlyUpdate.");
		}
	}
	
	@Inject
	private Logger logger;
}
