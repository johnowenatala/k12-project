package cl.k12.sitecreator.services;


import org.apache.tapestry5.Asset;
import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.services.ComponentSource;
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
import cl.k12.core.pages.EmbeddedResourcePage;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.sitecreator.model.LocalAssetUploadedFile;

public final class LocalAssetAdapter extends AbstractExtension implements
		EmbeddedResourceAdapter {

	public static final String name = "LocalAssetAdapter";
	public static final short version = (short)1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.EmbeddedResourceAdapter);
	

    private ComponentSource componentSource;
	
	public LocalAssetAdapter(LocalizedMessages localizedMessages,
			ServiceResources serviceResources,
			ComponentSource componentSource) {
		super(localizedMessages,serviceResources);
		this.componentSource = componentSource;
	}
	
	@Override
	public Object[] decodeCreate(EmbeddedResourceExtension extension,
			Resource ownerResource, EmbeddedResourceType type, Object... params)
			throws IllegalArgumentException {
		if (!extension.needFileToCreate(type)) {
			return params;
		}
		if (params.length < 1 || !(params[0] instanceof Asset)) {
			throw new IllegalArgumentException("Asset needed");
		}
		Asset asset = (Asset)params[0];
		UploadedFile uploaded = new LocalAssetUploadedFile(asset.getResource());
		params[0] = uploaded;
        return params;
	}
	
	@Override
	public Object encodeCreateResponse(EmbeddedResource embeddedResource,
			EmbeddedResourceExtension extension) {
		IEmbeddedResourcePage page = (IEmbeddedResourcePage)componentSource.getPage(EmbeddedResourcePage.class);
		return page.getViewURI(
				embeddedResource.getResource().getId(),
				embeddedResource.getId());
	}

	@Override
	public Object encodeExceptionCreateResponse(Exception e) {
		return null;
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
