package cl.k12.core.extensions;

import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.LocalizedMessages;

public abstract class AbstractEmbeddedResourceContainerExtension extends 
		AbstractVersionedResourceExtension implements ResourceExtension {

	private EmbeddedResourceManager manager;
	
	public AbstractEmbeddedResourceContainerExtension(LocalizedMessages localizedMessages, ServiceResources serviceResources, ComponentSource componentSource, ComponentClassResolver resolver, EmbeddedResourceManager embeddedResourceManager,DAOFactory factory) {
		super(localizedMessages, serviceResources,componentSource, resolver,factory);
		this.manager = embeddedResourceManager;
	}


	@Override
	public void delete(VersionedResourceData versionedResourceData, Resource resource) throws CantHandleResourceTypeException, ResourceException {
		assertCanHandle(resource);
		try {
			manager.delete(getEmbeddedResourceContainers(versionedResourceData), resource);
		} catch (CantHandleEmbeddedResourceTypeException e) {
			throw new ResourceException(e);
		}
		super.delete(versionedResourceData, resource);
	}
	
	@Override
	public VersionedResourceData load(VersionedResourceData versionedResourceData, Resource resource) throws CantHandleResourceTypeException, ResourceException {
		versionedResourceData = super.load(versionedResourceData, resource);
			try {
				manager.load(getEmbeddedResourceContainers(versionedResourceData), resource);
			} catch (CantHandleEmbeddedResourceTypeException e) {
				throw new ResourceException(e);
			}
		return versionedResourceData;
	}
	
	/**
	 * Se espera que en beforeSave la extension haya determinado el size base de este resource.
	 */
	@Override
	public final void realSave(VersionedResourceData versionedResourceData, Resource resource) throws ResourceException {
		super.realSave(versionedResourceData, resource);
		try {
			manager.save(getEmbeddedResourceContainers(versionedResourceData), resource, getTextEmbeddableResourceTypes(resource.getType()));
			long size = versionedResourceData.getSize();
			for (EmbeddedResourceContainer container : getEmbeddedResourceContainers(versionedResourceData)) {
				for (EmbeddedResource embeddedResource : container.getEmbeddedResources()) {
					size += embeddedResource.getSize();
				}
			}
			versionedResourceData.setSize(size);
		} catch (CantHandleEmbeddedResourceTypeException e) {
			throw new ResourceException(e);
		}
		super.realSave(versionedResourceData, resource);
	}

	protected List<EmbeddedResourceType> getTextEmbeddableResourceTypes(ResourceType type) {
		List<EmbeddedResourceType> empty = Collections.emptyList();
		return empty;
	}
	
	protected abstract List<EmbeddedResourceContainer> getEmbeddedResourceContainers(VersionedResourceData versionedResourceData);
	
}
