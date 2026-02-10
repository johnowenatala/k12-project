package cl.k12.core.pages;

import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.Asset;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.services.Configuration;
import cl.k12.core.services.ResourceManager;

//@IncludeJavaScriptLibrary({"${core.js}/core.js"})
@Import( library = {"${core.js}/core.js","${core.tinymce}/tiny_mce_popup.js","${core.js}/resourceBrowser.js"},
		stylesheet = {"${core.css}/core.css","${core.css}/baseStyle.css"})
public class ResourceBrowser {
	
	/**
	 * 
	 */
	private static final String CANCEL_BUTTON_ID = "cancelButton";

	/**
	 * 
	 */
	private static final String OK_BUTTON_ID = "okButton";

	@SuppressWarnings("unused")
	@Inject
	@Property
	private Configuration configuration;
	
	@SuppressWarnings("unused")
	@Inject
	@Path("context:favicon.ico")
	@Property
	private Asset favicon;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private ResourceManager resourceManager;
	
	@Property(write=false)
	private Long resourceId;

	void onAction() {
	}
	
	void onActivate() {
		
	}

	void onActivate(Object... params) {
		if(params != null && params.length > 0) {
			String candidateURL = StringUtils.join(params, "/");
			String shouldBeURL = pageRenderLinkSource.createPageRenderLinkWithContext(ViewCore.class, params[params.length-1]).toAbsoluteURI();
			if(shouldBeURL.contains(candidateURL)) {
				try {
					long possibleResourceId = Long.parseLong(params[params.length-1].toString());
					if(resourceManager.getAnyVersion(possibleResourceId) != null) {
						resourceId = possibleResourceId;
					}
				} catch (Exception doesnMatter) {
				}
			}
		}
	}
	
	void afterRender() {
		javaScriptSupport.addScript("viewResourceURL = '%s';", getViewResourceURL());
		if(resourceId != null && resourceId > 0) {
			javaScriptSupport.addScript("window.selectedResource = %s", resourceId);
		}
	}
	
	public String getViewResourceURL() {
		return pageRenderLinkSource.createPageRenderLinkWithContext(ViewCore.class, "_RESOURCE_").toURI();
	}
	
	public String getOkButtonId() {
		return OK_BUTTON_ID;
	}

	public String getCancelButtonId() {
		return CANCEL_BUTTON_ID;
	}
}
