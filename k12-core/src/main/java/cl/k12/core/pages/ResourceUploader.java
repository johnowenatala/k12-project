/**
 * $Id: ResourceUploader.java 2381 2010-10-04 23:05:08Z raul $
 */
package cl.k12.core.pages;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.ValidationTracker;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.apache.tapestry5.upload.components.Upload;
import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.exceptions.AccessNotAllowedException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.extensions.internal.BaseResourceAdapter;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.FeedbackMessagesSupport;

/**
 * 
 */
@Import( library = {"${core.js}/core.js","${core.tinymce}/tiny_mce_popup.js","${core.js}/resourceBrowser.js"},
		stylesheet = {"${core.css}/core.css","${core.css}/baseStyle.css"} )
public class ResourceUploader {

	/**
	 * 
	 */
	private static final String UPLOAD_TO_SHOW_ID = "uploadToShow";

	@Property
	private UploadedFile uploadedMedia;

	@SuppressWarnings("unused")
	@Inject
	@Property
	private Configuration configuration;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@InjectComponent
	private Upload mediaToUpload;
	
	@SuppressWarnings("unused")
	@Inject
	@Path("context:favicon.ico")
	@Property
	private Asset favicon;

	@SuppressWarnings("unused")
	@Inject
	@Path("${core.images}/fileinputs.png")
	@Property
	private Asset uploadImageAsset;

	private Resource resource;
	
	@Property
	private String type;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private EmbeddedResourceManager embeddedResourceManager;
	
	@InjectPage
	private EmbeddedResourcePage embeddedResourcePage;
	
	void onActivate() throws AccessNotAllowedException {
		if (permissionErrorMessage != null && !permissionErrorMessage.isEmpty()) {
			return;
		}
		if(resource != null) {
			if(!accessControlManager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), resource)) {
				throw new AccessNotAllowedException("No tiene permisos para adjuntar archivos en este material");
			}
		} else {
			throw new AccessNotAllowedException("Debe especificar un material en el que adjuntará archivos.");
		}
	}
	
	@Persist(PersistenceConstants.FLASH)
	@Property(write=false)
	private String permissionErrorMessage;
	
	Object onException(Throwable cause) {
		if (cause.getCause() != null && cause.getCause().getCause() instanceof AccessNotAllowedException) {
			permissionErrorMessage = cause.getCause().getMessage();
		}
		return ResourceUploader.class;
	}
	
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String url;
	
	@InjectComponent
	private Form uploadMedia;
	
	void onActivate(Resource resource, String type, boolean newRequest) {
		url = null;
	}

	void onActivate(Resource resource, String type) {
		this.resource = resource;
		this.type = type;
	}
	
	Object onPassivate() {
		if(resource != null) {
			return new Object[]{this.resource.getId(), type};
		}
		return null;
	}
	
	private static String IMAGE_TYPE = "image";
	private static String MEDIA_TYPE = "media";
	private static String FILE_TYPE = "file";
	
	@Inject
	private Messages messages;
	
	
	void onSuccess() {
		String embeddedType = null;
		if (IMAGE_TYPE.equals(type)) {
			embeddedType = "Image";
		} else if (MEDIA_TYPE.equals(type)) {
			embeddedType = "Flash";
		} else {
			embeddedType = "General";
		}
		try {
			EmbeddedResource newImage = (EmbeddedResource)embeddedResourceManager.create(resource.getId(), embeddedResourceManager.findAdapter(BaseResourceAdapter.name), embeddedType, (short)1, uploadedMedia);
			url = embeddedResourcePage.getViewURI(resource.getId(), newImage.getId());
		} catch (K12RuntimeException e) {
			if (e.getCause() instanceof IllegalArgumentException) {
				uploadMedia.recordError(messages.get(embeddedType + "NotValid"));
			}
		} catch (Exception e) {
			uploadMedia.recordError("Error desconocido.");
		}
	}
	
	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;
	
	void afterRender() {
		ValidationTracker tracker = uploadMedia.getDefaultTracker();
		if (tracker != null) {
			for (String message : tracker.getErrors()) {
				feedbackMessagesSupport.error(message);
			}
		}
		if (url != null && !url.isEmpty()) {
			javaScriptSupport.addScript("FileBrowserDialogue.selectUploadedImage('%s');", url);
		}
		javaScriptSupport.addScript("$('%s').observe('change',function(){$('%s').value = this.value;});",
				mediaToUpload.getClientId(),
				UPLOAD_TO_SHOW_ID
		);
	}
	
	public String getUploadToShowId() {
		return UPLOAD_TO_SHOW_ID;
	}
}
