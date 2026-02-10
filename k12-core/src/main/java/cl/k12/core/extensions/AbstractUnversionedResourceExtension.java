package cl.k12.core.extensions;

import static cl.k12.core.util.Defense.notNull;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.util.Defense;

public abstract class AbstractUnversionedResourceExtension extends AbstractExtension implements ResourceExtension {

	protected ComponentSource componentSource;
	protected ComponentClassResolver resolver;
	protected DAOFactory factory;
	
	/**
	 * Crea una resource extension sin informacion versionada ni streamResponses.
	 * Recibe un servicio de localizacion de mensajes.
	 * @param localizedMessages Servicio de localizacion de mensajes
	 * @param hasStreamResponse Si es que tiene streamResponse para alguna accion
	 */
	public AbstractUnversionedResourceExtension(LocalizedMessages localizedMessages, 
			ServiceResources serviceResources,
			ComponentSource componentSource,
			ComponentClassResolver resolver,
			DAOFactory factory) {
		super(localizedMessages,serviceResources);
		this.componentSource = componentSource;
		this.resolver = resolver;
		this.factory = factory;
	}
	
	public Resource createNew(ResourceType type) throws CantHandleResourceTypeException {
		assertCanHandle(type);
		try {
			Resource newResource = getClass(type).newInstance();
			newResource.setName(localizedMessages.forClass(getClass()).get("defaultName"));
			return newResource;
		} catch (Exception e) {
			throw new CantHandleResourceTypeException(type,e);
		}
	}

	public VersionedResourceData createNew(Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException {
		throw new UnsupportedOperationException();
	}

	public void delete(Resource resource) {
		// TODO Auto-generated method stub
	}

	public void delete(VersionedResourceData versionedResourceData, Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException, ResourceException {
		throw new UnsupportedOperationException();
	}

	public ResponseType getResponseType(ResourceExtensionAction action,
			Resource resource) {
		return ResponseType.COMPONENT;
	}
	
	public String getTitle(ResourceExtensionAction action, Resource resource) {
		return resource==null?"null":resource.getName();
	}

	public Resource load(Resource resource) throws CantHandleResourceTypeException {
		assertCanHandle(resource);
		Resource newResource = getDAO(getClass(resource.getType())).doRetrieve(resource.getId(), false);
		newResource.setType(resource.getType());
		return newResource;
	}
	
	public VersionedResourceData load(VersionedResourceData versionedResourceData, Resource resource) throws CantHandleResourceTypeException, ResourceException {
		throw new UnsupportedOperationException();
	}

	protected void beforeSave(Resource resource) { }
	
	public void save(Resource resource) throws CantHandleResourceTypeException {
		assertCanHandle(resource);
		beforeSave(resource);
		factory.flush();
		save(resource,getClass(resource.getType()));
	}
	
	private <T extends Resource> void save(Resource resource, Class<T> clazz){
		
		getDAO(clazz).doSave(Defense.cast(resource, clazz, "resource"));
	}

	public void save(VersionedResourceData versionedResourceData, Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException, ResourceException {
		throw new UnsupportedOperationException();
	}

	protected abstract Class<? extends Resource> getClass(ResourceType type);

	protected abstract <T extends Resource> SitedGenericDAO<T, Long> getDAO(Class<T> clazz);
	
	protected final void assertCanHandle(Resource resource) throws CantHandleResourceTypeException {
		notNull(resource,"resource");
		assertCanHandle(resource.getType());
	}
	
	protected final void assertCanHandle(ResourceType resourceType) throws CantHandleResourceTypeException {
		notNull(resourceType,"resourceType");
		if (!types().contains(resourceType)) {
			throw new CantHandleResourceTypeException(resourceType);
		}
	}
	
	@SuppressWarnings("unchecked")
	protected final Component getPage(Class pageClass) {
		return componentSource.getPage(pageClass);
	}
}
