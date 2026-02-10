package cl.k12.formbox;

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

public class FormBoxAdapterExtension extends AbstractExtension implements EmbeddedResourceAdapter {

	public static final String name = "FormBoxAdapter";
	public static final short version = (short) 1;

	public static final ExtensionHeader header = new ExtensionHeader(name, version,
			ExtensionType.EmbeddedResourceAdapter);

	public FormBoxAdapterExtension(LocalizedMessages localizedMessages, ServiceResources serviceResources) {
		super(localizedMessages, serviceResources);
	}

	@Override
	public Object[] decodeCreate(EmbeddedResourceExtension extension, Resource ownerResource,
			EmbeddedResourceType type, Object... params) throws IllegalArgumentException {
		return params;
	}

	@Override
	public Object encodeCreateResponse(EmbeddedResource embeddedResource, EmbeddedResourceExtension extension) {
		return embeddedResource;
	}

	@Override
	public Object encodeExceptionCreateResponse(Exception e) {
		return e;
	}

	@Override
	public boolean isDirectCreateResponse() {
		return false;
	}

	@Override
	public ExtensionHeader getHeader() {
		return header;
	}

	@Override
	public String name() {
		return name;
	}

	@Override
	public short version() {
		return version;
	}

}
