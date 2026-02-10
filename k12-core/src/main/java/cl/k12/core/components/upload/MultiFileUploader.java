/**
 * $Id: MultiFileUploader.java 3252 2011-11-03 19:29:46Z raul $
 */
package cl.k12.core.components.upload;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentEventCallback;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Events;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.apache.tapestry5.upload.services.MultipartDecoder;
import org.apache.tapestry5.upload.services.UploadedFile;
import org.apache.tapestry5.util.TextStreamResponse;

/**
 * Este componente crea un subidor de archivos, pero éstos son subidos en
 * diferentes requests, uno a uno.
 */
@Events(MultiFileUploader.EVENT)
@Import(library={"${core.lib}/plupload/plupload.js", "${core.lib}/plupload/plupload.html5.js", "${core.lib}/plupload/plupload.flash.js", "${core.lib}/plupload/plupload.html4.js"})
public class MultiFileUploader {
	
	public static class MultiFileUploaderEventResponse {
		
		private boolean success = false;
		
		private String message;
		
		private JSONObject callbackParams;

		/**
		 * @param success
		 * @param message
		 * @param callbackParams
		 */
		public MultiFileUploaderEventResponse(boolean success, String message, JSONObject callbackParams) {
			this.success = success;
			this.message = message;
			this.callbackParams = callbackParams;
		}
		
		/**
		 * @param success
		 * @param message
		 */
		public MultiFileUploaderEventResponse(boolean success, String message) {
			this.success = success;
			this.message = message;
		}
		
		/**
		 * @param success
		 */
		public MultiFileUploaderEventResponse(boolean success) {
			this.success = success;
		}

		/**
		 * @return the success
		 */
		public boolean isSuccess() {
			return success;
		}

		/**
		 * @return the message
		 */
		public String getMessage() {
			return message;
		}

		/**
		 * @return the callbackParams
		 */
		public JSONObject getCallbackParams() {
			return callbackParams;
		}
		
	}

	public static final String EVENT = "FileSubmitted";

	private static final String CONTROL_NAME = "fileToUpload";

	@Parameter(defaultPrefix=BindingConstants.LITERAL)
	private String callback;
	
	@Inject
	private MultipartDecoder decoder;

	@Inject
	private ComponentResources resources;

	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	@Path("${core.lib}/plupload/plupload.flash.swf")
	private Asset pluploadFlash;

	@Property(write=false)
	private String idPrefix;
	
	private MultiFileUploaderEventResponse containerResult;

	void setupRender() {
		idPrefix = javaScriptSupport.allocateClientId(resources);
	}

	void afterRender(MarkupWriter writer) {
		JSONObject specs = new JSONObject().put("clientId", idPrefix).put("controlName", CONTROL_NAME).
				put("extensionsPaths", new JSONObject().put("flash", pluploadFlash.toClientURL()));
		if (resources.isBound("callback")) {
			specs.put("callback", callback);
		}
		javaScriptSupport.addInitializerCall("MultiUploader", specs);
	}

	Object onSubmit(){
		UploadedFile uploaded = decoder.getFileUpload(CONTROL_NAME);

		if (uploaded != null) {
			if (uploaded.getFileName() == null || uploaded.getFileName().length() == 0)
				uploaded = null;
		}

		resources.triggerEvent(EVENT, new Object[]{uploaded}, new ComponentEventCallback<MultiFileUploaderEventResponse>() {

			@Override
			public boolean handleResult(MultiFileUploaderEventResponse result) {
				containerResult = result;
				return true;
			}
		});
		
		return generateResponse();
	}
	
	private TextStreamResponse generateResponse() {
		JSONObject returnValue = new JSONObject().put("jsonrpc", "2.0").put("success", containerResult.success);
		returnValue.put("message", containerResult.message);
		if (containerResult.callbackParams != null) {
			returnValue.put("callbackParams", containerResult.callbackParams);
		}
		return new TextStreamResponse("text/plain", returnValue.toCompactString());
	}
	
}
