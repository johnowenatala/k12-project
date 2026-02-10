package cl.k12.core.services.impl;

import static cl.k12.core.util.Defense.notBlank;
import static cl.k12.core.util.Defense.notNull;

import java.util.Date;
import java.util.List;

import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.hibernate.HibernateException;
import org.slf4j.Logger;

import cl.k12.core.exceptions.CantHandleTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.ResourceNameAlreadyPresentException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.dao.ResourceDAO;
import cl.k12.core.model.dao.ResourceIndexDAO;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourcePermission;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.TypesRegistry;
import cl.k12.core.services.UserManager;
import cl.k12.core.services.VersionedResourceDataManager;
import cl.k12.core.util.NameNumberer;

public final class ResourceManagerImpl implements ResourceManager {

	private DAOFactory factory;
	private VersionedResourceDataManager vrdManager;
	private Configuration config;
	private Logger log;
	private SiteLoader siteLoader;
	private LocalizedMessages localizedMessages;
	private TypesRegistry typesRegistry;
	private UserManager userManager;

	//private HibernateSessionManager hsm;

	public ResourceManagerImpl(Configuration config, DAOFactory factory,
			VersionedResourceDataManager vrdManager, Logger log,
			SiteLoader siteLoader,LocalizedMessages localizedMessages,HibernateSessionManager hsm,
			TypesRegistry typesRegistry, UserManager userManager) {
		this.config = config;
		this.factory = factory;
		this.vrdManager = vrdManager;
		this.log = log;
		this.siteLoader = siteLoader;
		this.localizedMessages = localizedMessages;
	//	this.hsm = hsm;
		this.typesRegistry = typesRegistry;
		this.userManager = userManager;
	}

	public Resource createNew(ResourceType type,Folder where) throws UnhandleableException, DatabaseException {
		notNull(type,"type");
		notNull(where,"where");
		ResourceExtension extension = config.getExtension(type);
		if (extension.types() == null || !extension.types().contains(type)) {
			throw new UnhandleableException(localizedMessages.forClass(ResourceManagerImpl.class).get("unableToLoadResourceType"));
		}
		try {
			Resource newResource = extension.createNew(type);
			newResource.setId(0);
			newResource.setSite(siteLoader.getThisSite());
			if (newResource.getName() == null || "".equals(newResource.getName().trim())) {
				//TODO: Locale me!
				newResource.setName(localizedMessages.forClass(ResourceManagerImpl.class).get("newResourceName"));
			}
			while(true) {
				try {
					where.add(newResource);
					break;
				} catch (ResourceNameAlreadyPresentException e) {}
				newResource.setName(NameNumberer.nextName(newResource.getName()));
			}
			newResource.setParent(where);
			newResource.setCreatedAt(new Date());
			newResource.setLastModified(null);
			newResource.setPublishedDate(null);
			newResource.setType(type);
			//copiar los permisos
			newResource.setPermission((ResourcePermission)where.getPermission().clone());
			//Pero con el usuario actual como duenio 
			newResource.getPermission().setOwner(userManager.getCurrentUser());
			getDAO().doSave(newResource);
			extension.save(newResource);
			factory.flush();
			if (newResource.isVersioned()) {
				vrdManager.startVersioning(newResource);
			}
			getResourceIndexDAO().insertResourceIndex(newResource);
			factory.commit();
			return newResource;
		} catch (CloneNotSupportedException e) {
			//ESTO NO DEBIERA PASAR
			log.error("ERROR IMPERDONABLE: Todo lo clonado debiera ser clonable!",e);
			throw new RuntimeException(e);
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (ResourceException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (CantHandleTypeException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (UnhandleableException e) {
			factory.rollback();
			throw e;
		} catch (DatabaseException e) {
			factory.rollback();
			throw e;
		}
	}

	public Resource get(long resourceId) throws UnhandleableException, DatabaseException {
		return getResource(resourceId, ResourceVersion.CURRENT);
	}
	public Resource get(Resource resource) throws UnhandleableException, DatabaseException {
		notNull(resource,"resource");
		return getResource(resource.getId(),ResourceVersion.CURRENT);
	}

	public Resource get(long resourceId, ResourceVersion version) throws UnhandleableException, DatabaseException {
		return getResource(resourceId, version);
	}
	
	public Resource get(Resource resource, ResourceVersion version) throws UnhandleableException, DatabaseException {
		notNull(resource,"resource");
		return getResource(resource.getId(),version);
	}
	
	public List<Resource> listFoldersContaining(long whereId, List<ResourceType> types, boolean includeSubfolders) {
		Folder folder = factory.getFolderDAO().doRetrieve(whereId, false);
		return listFoldersContaining(folder, types, includeSubfolders);
	}
	public List<Resource> listFoldersContaining(Folder where, List<ResourceType> types, boolean includeSubfolders) {
		if(where == null) {
			where = config.getRootFolder();
		}
		List<Resource> resources = getDAO().listFoldersContaining(where, types, includeSubfolders);
//		for(Resource res : resources) {
//			System.out.println("##" + res.getId());
//		}
		return resources;
	}

	public List<Resource> listResources(long parentFolderId, List<ResourceType> types, boolean includeSubfolders) {
		Folder folder = factory.getFolderDAO().doRetrieve(parentFolderId, false);
		return listResources(folder, types, includeSubfolders);
	}
	public List<Resource> listResources(Folder parentFolder, List<ResourceType> types, boolean includeSubfolders) {
		if(parentFolder == null) {
			parentFolder = config.getRootFolder();
		}
		List<Resource> resources = getDAO().listResources(parentFolder, types, includeSubfolders);
		return resources;
	}
	
	public boolean hasCurrentVersion (long resourceId) throws DatabaseException {
		return vrdManager.hasVersion(resourceId, ResourceVersion.CURRENT);
	}
	public boolean hasCurrentVersion (Resource resource) throws DatabaseException {
		notNull(resource, "resource");
		return vrdManager.hasVersion(resource.getId(), ResourceVersion.CURRENT);
	}

	public boolean hasLastVersion (long resourceId) throws DatabaseException {
		return vrdManager.hasVersion(resourceId, ResourceVersion.LAST);
	}
	public boolean hasLastVersion (Resource resource) throws DatabaseException {
		notNull(resource, "resource");
		return vrdManager.hasVersion(resource.getId(), ResourceVersion.LAST);
	}

	public void delete(long resourceId) throws DatabaseException, UnhandleableException {
		delete(getResource(resourceId));
	}
	public void delete(Resource resource) throws DatabaseException, UnhandleableException {
		notNull(resource,"resource");
		try {
			if (isDeleted(resource)) {
				return;
			}
			while(true) {
				try {
					moveTo(resource, config.getTrashFolder());
					return;
				} catch (ResourceNameAlreadyPresentException e) {}
				resource.setName(NameNumberer.nextName(resource.getName()));
			}
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (DatabaseException e) {
			factory.rollback();
			throw e;
		}
	}

	public void emptyTrash() throws DatabaseException {
		//TODO: implementar esto. Recordar hacer commit
		throw new UnsupportedOperationException("Not supported yet.");
	}

	public void moveTo(long resourceId, long toId) throws ResourceNameAlreadyPresentException, DatabaseException {
		try {
			moveTo(getResource(resourceId), (Folder)get(toId));
		} catch (UnhandleableException e) {
			throw new K12RuntimeException(e);
		}
	}
	
	public void moveTo(Resource resource, Folder to) throws ResourceNameAlreadyPresentException, DatabaseException {
		notNull(resource, "resource");
		notNull(to, "to");
		try {
			Folder oldParent = resource.getParent();
			to.add(resource);
			resource.setParent(to);
			oldParent.remove(resource);
			getDAO().doSave(resource);
			factory.flush();
			//TODO: Fijarse que quizas haya que guardar este oldParent
			getResourceIndexDAO().updateResourceAncestors(resource);
			factory.commit();
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (DatabaseException e) {
			factory.rollback();
			throw e;
		} catch (ResourceNameAlreadyPresentException e) {
			factory.rollback();
			throw e;			
		}
		
	}

	public Resource copy(long resourceId, long toId) throws DatabaseException, UnhandleableException {
		try {
			return copy(getResource(resourceId), (Folder)get(toId));
		} catch (UnhandleableException e) {
			throw new K12RuntimeException(e);
		}
	}
	
	public Resource copy(Resource resource, Folder to) throws DatabaseException, UnhandleableException {
		notNull(resource, "resource");
		notNull(to, "to");
		ResourceExtension extension = config.getExtension(resource.getType());
		try {
			Resource newResource = (Resource)resource.clone();
			//TODO: copiar los permisos
			while(true) {
				try {
					to.add(newResource);
					break;
				} catch (ResourceNameAlreadyPresentException e) {}
				newResource.setName(NameNumberer.nextName(newResource.getName()));
			}
			//TODO: Fijarse que quizas haya que guardar "to"
			newResource.setParent(to);
			getDAO().doSave(newResource);
			extension.save(newResource);
			vrdManager.fullCopy(resource, newResource);
			getResourceIndexDAO().insertResourceIndex(newResource);
			factory.commit();
			return newResource;
		} catch (CloneNotSupportedException e) {
			//ESTO NO DEBIERA PASAR
			log.error("ERROR IMPERDONABLE: Todo lo clonado debiera ser clonable!",e);
			throw new RuntimeException(e);
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (ResourceException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (CantHandleTypeException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (DatabaseException e) {
			factory.rollback();
			throw e;
		}
	}
	
	public void publish(long resourceId) throws DatabaseException, UnhandleableException {
		publish(getResource(resourceId));
	}
	public void publish(Resource resource) throws DatabaseException, UnhandleableException {
		notNull(resource,"resource");
		long resourceId = resource.getId();
//		hsm.getSession().getTransaction().begin(); //TODO esta linea se puede quitar una vez q se resuelva el problema en tapestry-hibernate
		if (!resource.isVersioned()) {
			return;
		}
		if (!vrdManager.hasVersion(resourceId, ResourceVersion.NEXT)) {
			return;
		}
		try {
			if (vrdManager.hasVersion(resourceId, ResourceVersion.CURRENT)) {
				if (vrdManager.hasVersion(resourceId, ResourceVersion.LAST)) {
					vrdManager.delete(resource,ResourceVersion.LAST);
					// hacemos flush para que efectivamente se borre la versión LAST
					factory.flush();
				}
				vrdManager.move(resource, ResourceVersion.CURRENT, ResourceVersion.LAST);
				// hacemos flush para que efectivamente se mueva de CURRENT a LAST
				// no es necesario pues se hace un flush intermedio de lo q se borra dentro de move.
//				getDAO().flush();
			}
			vrdManager.copy(resource, ResourceVersion.NEXT, ResourceVersion.CURRENT);
//			resource.setModerationInfo(null);
			resource.setPublishedDate(new Date());
			resource.setDirty(false);
			getDAO().doSave(resource);
			factory.commit();
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (CantHandleTypeException e) {
			throw new UnhandleableException(localizedMessages.forClass(ResourceManagerImpl.class).get("unableToLoadResourceType"));
		} catch (ResourceException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (DatabaseException e) {
			factory.rollback();
			throw e;
		}
	}

	public void replaceEditVersionWith(long resourceId, ResourceVersion version) throws DatabaseException, UnhandleableException {
		if (version == ResourceVersion.NEXT) {
			return;
		}
		replaceEditVersionWith(getResource(resourceId), version);
	}
	public void replaceEditVersionWith(Resource resource, ResourceVersion version) throws DatabaseException, UnhandleableException {
		if (version == ResourceVersion.NEXT) {
			return;
		}
		try {
			if (!resource.isVersioned()) {
				return;
			}
			long resourceId = resource.getId();
			if (vrdManager.hasVersion(resourceId, ResourceVersion.NEXT)) {
				vrdManager.delete(resource, ResourceVersion.NEXT);				
			}
			if (version == null || !vrdManager.hasVersion(resourceId, version)){
				vrdManager.startVersioning(resource);
			} else {
				vrdManager.copy(resource, version, ResourceVersion.NEXT);
			}
			//TODO: eliminar la informaicon de moderacion en este punto
			getDAO().doSave(resource);
			factory.commit();
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (ResourceException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (CantHandleTypeException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (DatabaseException e) {
			factory.rollback();
			throw e;
		}
	}
	
	public void rename(Resource resource, String newName) throws DatabaseException {
		notNull(resource, "resource");
		newName = notBlank(newName, "newName");
		resource.setName(newName);
		try {
			getDAO().doSave(resource);
			factory.commit();
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		}
	}

	public void save(Resource resource) throws DatabaseException, UnhandleableException {
		notNull(resource,"resource");
		ResourceExtension extension = config.getExtension(resource.getType());
		try {
			resource.setDirty(true);
			getDAO().doSave(resource);
			extension.save(resource);
			if (resource.isVersioned()) {
				vrdManager.save(resource);
			}
			factory.commit();
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (ResourceException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (CantHandleTypeException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (DatabaseException e) {
			factory.rollback();
			throw e;
		}
	}

	private Resource getResource(long resourceId, ResourceVersion version) throws UnhandleableException, DatabaseException {
		notNull(version,"version");
		try {
			Resource resource = getResource(resourceId);
			if (isDeleted(resource)) {
				return null;
			}
			ResourceExtension extension = config.getExtension(resource.getType());
			try {
				resource = extension.load(resource);
			} catch (CantHandleTypeException e) {
				throw new UnhandleableException(localizedMessages.forClass(ResourceManagerImpl.class).get("unableToLoadResourceType"));
			}
			if (resource == null) {
				return null;
			}
			if (resource.isVersioned()) {
				VersionedResourceData vrd = vrdManager.get(resource,version);
				if (vrd == null) {
					return null;
				}
				resource.setVersionedResourceData(vrd);
				resource.setVersion(version);
			}
			return resource;
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		} catch (ResourceException e) {
			factory.rollback();
			Throwable t = e.getCause();
			if (t instanceof FileNotFoundException || t instanceof FileTemporarilyUnavailableException) {
				throw new K12RuntimeException(t);
			}
			throw new UnhandleableException(e.getMessage());
		} catch (CantHandleTypeException e) {
			throw new UnhandleableException(localizedMessages.forClass(ResourceManagerImpl.class).get("unableToLoadResourceType"));
		}
	}

	private Resource getResource(long resourceId) throws UnhandleableException, DatabaseException {
		try {
			Resource resource = getDAO().retrieveOnThisSite(resourceId);
			if (resource == null) {
				throw new UnhandleableException(localizedMessages.forClass(ResourceManagerImpl.class).get("unableToLoadResourceType"));
			}
			resource.setType(typesRegistry.getFullResourceType(resource.getType()));
			return resource;
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
	}

	private boolean isDeleted(Resource resource) {
		return getResourceIndexDAO().checkAncestor(resource, config.getTrashFolder());
	}

	private ResourceDAO getDAO() {
		return factory.getResourceDAO();
	}
	private ResourceIndexDAO getResourceIndexDAO() {
		return factory.getResourceIndexDAO();
	}

	public Resource getAnyVersion(long id) {
		try {
			if(vrdManager.hasVersion(id, ResourceVersion.CURRENT)) {
				return get(id, ResourceVersion.CURRENT);
			} else if(vrdManager.hasVersion(id, ResourceVersion.NEXT)) {
				return get(id, ResourceVersion.NEXT);
			} else if(vrdManager.hasVersion(id, ResourceVersion.LAST)) {
				return get(id, ResourceVersion.LAST);
			}
			return get(id);
		} catch (UnhandleableException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (DatabaseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;
	}
}
