/**
 * $Id: BaseResourceAdapter.java 2309 2010-08-27 23:22:54Z raul $
 */
package cl.k12.core.extensions.internal;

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

/**
 * 
 */
public class BaseResourceAdapter extends AbstractExtension implements EmbeddedResourceAdapter {

	public static final String name = "BaseAdapter";
	public static final short version = (short)1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.EmbeddedResourceAdapter);
	
	/**
	 * @param localizedMessages
	 * @param serviceResources
	 */
	public BaseResourceAdapter(LocalizedMessages localizedMessages, ServiceResources serviceResources) {
		super(localizedMessages, serviceResources);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.EmbeddedResourceAdapter#decodeCreate(cl.k12.core.extensions.EmbeddedResourceExtension, cl.k12.core.model.entities.Resource, cl.k12.core.model.entities.EmbeddedResourceType, java.lang.Object[])
	 */
	@Override
	public Object[] decodeCreate(EmbeddedResourceExtension extension, Resource ownerResource, EmbeddedResourceType type, Object... params)
			throws IllegalArgumentException {
		return params;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.EmbeddedResourceAdapter#encodeCreateResponse(cl.k12.core.model.entities.EmbeddedResource, cl.k12.core.extensions.EmbeddedResourceExtension)
	 */
	@Override
	public Object encodeCreateResponse(EmbeddedResource embeddedResource, EmbeddedResourceExtension extension) {
		return embeddedResource;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.EmbeddedResourceAdapter#encodeExceptionCreateResponse(java.lang.Exception)
	 */
	@Override
	public Object encodeExceptionCreateResponse(Exception e) {
		return e;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.EmbeddedResourceAdapter#isDirectCreateResponse()
	 */
	@Override
	public boolean isDirectCreateResponse() {
		return false;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.Extension#getHeader()
	 */
	@Override
	public ExtensionHeader getHeader() {
		return header;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.Extension#name()
	 */
	@Override
	public String name() {
		return name;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.Extension#version()
	 */
	@Override
	public short version() {
		return version;
	}

}
