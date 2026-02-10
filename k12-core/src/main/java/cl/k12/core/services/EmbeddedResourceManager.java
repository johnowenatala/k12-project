package cl.k12.core.services;

import java.util.Collection;
import java.util.List;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.Resource;

public interface EmbeddedResourceManager {

	public Object create(long resourceId, EmbeddedResourceAdapter adapter, 
			String embeddedResourceTypeName, short embeddedResourceTypeVersion,
			Object ... params) throws IllegalArgumentException, CantHandleEmbeddedResourceTypeException, K12RuntimeException;
	
	public EmbeddedResourceAdapter findAdapter(String adapterName) throws NoSuchAdapterException;
	
	EmbeddedResource get(long embeddedResourceId) throws UnhandleableException, DatabaseException, CantHandleEmbeddedResourceTypeException;

	public void load(Collection<EmbeddedResourceContainer> embeddedResourceContainers, Resource resource) throws CantHandleEmbeddedResourceTypeException;

	public void save(Collection<EmbeddedResourceContainer> embeddedResourceContainers, Resource resource, List<EmbeddedResourceType> searchableEmbeddedResourceTypes) throws CantHandleEmbeddedResourceTypeException;

	public void delete(Collection<EmbeddedResourceContainer> embeddedResourceContainers, Resource resource) throws CantHandleEmbeddedResourceTypeException;
	
	public void delete(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException;

	public Object getViewResponse(long resourceId, long embeddedResourceId, Object... params) throws IllegalArgumentException, CantHandleEmbeddedResourceTypeException, K12RuntimeException;
	
}
