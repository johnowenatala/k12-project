/**
 * $Id: Thumbnail.java 2467 2010-11-04 21:37:33Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ClientElement;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.ImageSize;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.pages.EmbeddedResourcePage;

/**
 * 
 */
public class Thumbnail implements ClientElement {

	@Parameter(value = "prop:componentResources.id", defaultPrefix = BindingConstants.LITERAL)
	private String clientId;

	@Parameter(allowNull = false, cache = true, defaultPrefix = BindingConstants.PROP, principal = true, required = true)
	private EmbeddedResource eresource;
	
	@Inject
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private ComponentResources resources;
	
	@InjectPage
	private EmbeddedResourcePage embeddedResourcePage;

	private String assignedClientId;

	void beginRender(MarkupWriter writer) {
		String src = embeddedResourcePage.getViewURI(eresource.getResource().getId(), eresource.getId(), ImageSize.THUMB);
		writer.element("img", "id", getClientId(), "src", src, "alt", "thumbnail");
		resources.renderInformalParameters(writer);
	}
	
	void afterRender(MarkupWriter writer) {
		writer.end();
	}
	
	void setupRender() {
		assignedClientId = javaScriptSupport.allocateClientId(clientId);
	}

	/* (non-Javadoc)
	 * @see org.apache.tapestry5.ClientElement#getClientId()
	 */
	@Override
	public String getClientId() {
		return assignedClientId;
	}
}
