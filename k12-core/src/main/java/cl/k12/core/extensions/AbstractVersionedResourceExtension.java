package cl.k12.core.extensions;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.util.Defense;

public abstract class AbstractVersionedResourceExtension extends 
		AbstractUnversionedResourceExtension implements ResourceExtension {

	public AbstractVersionedResourceExtension(LocalizedMessages localizedMessages, ServiceResources serviceResources, ComponentSource componentSource, ComponentClassResolver resolver, DAOFactory factory) {
		super(localizedMessages, serviceResources,componentSource, resolver,factory);
	}

	@Override
	public VersionedResourceData createNew(Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException {
		assertCanHandle(resource);
		try {
			VersionedResourceData newResource = getVersionedClass(resource).newInstance();
			newResource.setSize(0);
			return newResource;
		} catch (Exception e) {
			throw new CantHandleResourceTypeException(resource.getType(), e);
		}
	}

	public void delete(VersionedResourceData versionedResourceData, Resource resource) throws CantHandleResourceTypeException, ResourceException {
		assertCanHandle(resource);
		delete(versionedResourceData, getVersionedClass(resource));
	}
	
	private <T extends VersionedResourceData> void delete(VersionedResourceData versionedResourceData, Class<T> clazz) {
		getVersionedDAO(clazz).doDelete((Defense.cast(versionedResourceData, clazz, "versionedResourceData")));
	}
	
	@Override
	public VersionedResourceData load(VersionedResourceData versionedResourceData, Resource resource) throws CantHandleResourceTypeException, ResourceException {
		assertCanHandle(resource);
		return getVersionedDAO(getVersionedClass(resource)).doRetrieve(
				versionedResourceData.getId(), false);
	}

	protected void beforeSave(VersionedResourceData versionedResourceData, Resource resource) { }
	
	@Override
	public void save(VersionedResourceData versionedResourceData, Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException, ResourceException {
		assertCanHandle(resource);
		beforeSave(versionedResourceData, resource);
		realSave(versionedResourceData, resource);
	}
	
	void realSave(VersionedResourceData versionedResourceData, Resource resource) throws ResourceException {
		save(versionedResourceData, getVersionedClass(resource));		
	}
	
	private <T extends VersionedResourceData> void save(VersionedResourceData versionedResourceData, Class<T> clazz) {
		getVersionedDAO(clazz).doSave(Defense.cast(versionedResourceData, clazz, "versionedResourceData"));
	}
	
	private Class<? extends VersionedResourceData> getVersionedClass(Resource resource) {
		return getVersionedClass(resource.getType());
	}

	protected abstract Class<? extends VersionedResourceData> getVersionedClass(ResourceType type);

	protected abstract <T extends VersionedResourceData> SitedGenericDAO<T, Long> getVersionedDAO(Class<T> clazz);	

}
