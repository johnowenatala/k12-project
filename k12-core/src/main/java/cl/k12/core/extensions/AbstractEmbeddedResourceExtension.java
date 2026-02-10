package cl.k12.core.extensions;

import static cl.k12.core.util.Defense.notNull;

import org.apache.tapestry5.ioc.ServiceResources;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.util.Defense;

public abstract class AbstractEmbeddedResourceExtension extends AbstractExtension implements EmbeddedResourceExtension {

	
	private DAOFactory factory;
	
	public AbstractEmbeddedResourceExtension(LocalizedMessages localizedMessages, ServiceResources serviceResources, DAOFactory factory) {
		super(localizedMessages, serviceResources);
		this.factory = factory;
	}

	public boolean needFileToCreate(EmbeddedResourceType type) {
		return false;
	}
	
	public EmbeddedResource createNew(Resource resource, EmbeddedResourceType embeddedResourceType, Object... args)
			throws CantHandleEmbeddedResourceTypeException, K12RuntimeException {
		assertCanHandle(embeddedResourceType);
		EmbeddedResource newEmbeddedResource = null;
		try {
			newEmbeddedResource = getClass(embeddedResourceType).newInstance();
		} catch (Exception e) {
			throw new CantHandleEmbeddedResourceTypeException(embeddedResourceType,e);
		}
		try {
			completeCreateNew(newEmbeddedResource, resource, embeddedResourceType, args);
			return newEmbeddedResource;
		} catch (K12RuntimeException e) {
			throw e;
		} catch (RuntimeException e) {
			throw new K12RuntimeException(e);
		}
	}
	
	protected abstract void completeCreateNew(EmbeddedResource newEmbeddedResource, Resource resource, EmbeddedResourceType embeddedResourceType , Object ... args);
	
	protected void beforeDelete(EmbeddedResource embeddedResource) {}
	protected void afterDelete(EmbeddedResource embeddedResource) {}
	
	public void delete(EmbeddedResource embeddedResource)
			throws CantHandleEmbeddedResourceTypeException {
		assertCanHandle(embeddedResource);
		beforeDelete(embeddedResource);
		factory.flush();
		delete(embeddedResource, getClass(embeddedResource.getType()));
		factory.flush();
		afterDelete(embeddedResource);
	}

	private <T extends EmbeddedResource> void delete(EmbeddedResource embeddedResource, Class<T> clazz) {
		getDAO(clazz).doDelete((Defense.cast(embeddedResource, clazz, "embeddedResource")));
	}
	
	public EmbeddedResource load(EmbeddedResource embeddedResource)
			throws CantHandleEmbeddedResourceTypeException {
		assertCanHandle(embeddedResource);
		EmbeddedResource loadedEmbeddedResource = getDAO(getClass(embeddedResource.getType())).doRetrieve(embeddedResource.getId(), false);
		loadedEmbeddedResource.setType(embeddedResource.getType());
		return loadedEmbeddedResource;
	}
	
//	protected void beforeSave(EmbeddedResource embeddedResource) { }
	
	public void save(EmbeddedResource embeddedResource)
			throws CantHandleEmbeddedResourceTypeException {
		assertCanHandle(embeddedResource);
//		beforeSave(embeddedResource);
//		getDAO(getClass(embeddedResource.getType())).flush();
		save(embeddedResource,getClass(embeddedResource.getType()));
	}
	
	private <T extends EmbeddedResource> void save(EmbeddedResource embeddedResource, Class<T> clazz){
		getDAO(clazz).doSave(Defense.cast(embeddedResource, clazz, "embeddedResource"));
	}


	protected final void assertCanHandle(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException {
		notNull(embeddedResource, "embeddedResource");
		assertCanHandle(embeddedResource.getType());
	}

	protected final void assertCanHandle(EmbeddedResourceType embeddedResourceType) throws CantHandleEmbeddedResourceTypeException {
		notNull(embeddedResourceType,"embeddedResourceType");
		if (!types().contains(embeddedResourceType)) {
			throw new CantHandleEmbeddedResourceTypeException(embeddedResourceType);
		}
	}

	protected abstract Class<? extends EmbeddedResource> getClass(EmbeddedResourceType embeddedResourceType);

	protected abstract <T extends EmbeddedResource> SitedGenericDAO<T, Long> getDAO(Class<T> clazz);

}
