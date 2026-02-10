package cl.k12.photoalbum;

import org.apache.tapestry5.ioc.ServiceResources;

import cl.k12.core.extensions.AbstractExtension;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.LocalizedMessages;

public class PhotoAlbumAdapterExtension extends AbstractExtension implements EmbeddedResourceAdapter {

	public static final String name = "PhotoAlbumAdapter";
	public static final short version = (short)1;

	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.EmbeddedResourceAdapter);
	
	public PhotoAlbumAdapterExtension(LocalizedMessages localizedMessages, ServiceResources serviceResources) {
		super(localizedMessages, serviceResources);
	}

	public Object[] decodeCreate(EmbeddedResourceExtension extension, Resource ownerResource,
			EmbeddedResourceType type, Object... params) throws IllegalArgumentException {
		return params;
	}

	public Object encodeCreateResponse(EmbeddedResource embeddedResource, EmbeddedResourceExtension extension) {
		return embeddedResource;
	}

	public Object encodeExceptionCreateResponse(Exception e) {
		return e;
	}

	public boolean isDirectCreateResponse() {
		return false;
	}

	public ExtensionHeader getHeader() {
		return header;
	}

	public String name() {
		return name;
	}

	public short version() {
		return version;
	}

}
