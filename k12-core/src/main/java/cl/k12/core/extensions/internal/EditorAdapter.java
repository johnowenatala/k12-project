package cl.k12.core.extensions.internal;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.upload.services.MultipartDecoder;
import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.extensions.AbstractExtension;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.ipages.IEmbeddedResourcePage;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.LocalizedMessages;

/**
 * @author John Owen
 *
 */
public class EditorAdapter extends AbstractExtension implements EmbeddedResourceAdapter {

	public static final String name = "Editor";
	public static final short version = (short)1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.EmbeddedResourceAdapter);
	
    private MultipartDecoder decoder;

    private ComponentSource componentSource;
    private ComponentClassResolver resolver;
	
    public EditorAdapter(LocalizedMessages localizedMessages, ServiceResources serviceResources,
    		MultipartDecoder decoder,
			ComponentSource componentSource,
			ComponentClassResolver resolver) {
		super(localizedMessages,serviceResources);
		this.decoder = decoder;
		this.componentSource = componentSource;
		this.resolver = resolver;
	}
    
	public Object[] decodeCreate(EmbeddedResourceExtension extension,
			Resource ownerResource, EmbeddedResourceType type, Object... params)
			throws IllegalArgumentException {
		if (!extension.needFileToCreate(type)) {
			return params;
		}
		UploadedFile uploaded = decoder.getFileUpload("NewFile");
        if (uploaded != null) {
            if (uploaded.getFileName() == null || uploaded.getFileName().length() == 0) {
            	uploaded = null;
            }
        }
        Object[] newParams = new Object[params.length + 1];
        newParams[0] = uploaded;
        System.arraycopy(params, 0, newParams, 1, params.length);
        return newParams;
	}

	public boolean isDirectCreateResponse() {
		return false;
	}
	
	public Object encodeCreateResponse(EmbeddedResource embeddedResource,
			EmbeddedResourceExtension extension) {
		String pageName = resolver.canonicalizePageName("EmbeddedResourcePage");
		IEmbeddedResourcePage page = (IEmbeddedResourcePage)componentSource.getPage(pageName);
		String url = page.getViewURI(
				embeddedResource.getResource().getId(),
				embeddedResource.getId());
		return "";
	}

	public Object encodeExceptionCreateResponse(Exception e) {
		e.printStackTrace();
		return "";
	}
	
	public String name() {
		return name;
	}
	
	public short version() {
		return version;
	}
	
	public ExtensionHeader getHeader() {
		return header;
	}
}
