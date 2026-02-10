package cl.k12.core.services.impl;

import static cl.k12.core.util.Defense.notNull;
import org.hibernate.HibernateException;
import org.slf4j.Logger;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.NoSuchVersionException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.dao.VersionedResourceDataIndexDAO;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.model.entities.VersionedResourceDataIndex;
import cl.k12.core.model.entities.VersionedResourceDataIndex.Index;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.VersionedResourceDataManager;

public class VersionedResourceDataManagerImpl implements
		VersionedResourceDataManager {


	private DAOFactory factory;
	private Configuration config;
	private Logger log;

	public VersionedResourceDataManagerImpl(Configuration config, DAOFactory factory,
			Logger log) {
		this.config = config;
		this.factory = factory;
		this.log = log;
	}

	public void startVersioning(Resource newResource) throws DatabaseException, UnhandleableException {
		notNull(newResource, "newResource");
//		factory.flush();
		ResourceExtension extension = config.getExtension(newResource.getType());
		try {
			VersionedResourceData vrd = extension.createNew(newResource);
			VersionedResourceDataIndex next = new VersionedResourceDataIndex(newResource,ResourceVersion.NEXT,vrd);
			extension.save(vrd,newResource);
			factory.flush();
			getDAO().doSave(next);
			newResource.setVersionedResourceData(vrd);
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} catch (CantHandleResourceTypeException e) {
			factory.rollback();
			throw new UnhandleableException(e.getMessage());
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}

	public VersionedResourceData get(Resource resource, ResourceVersion version)
			throws DatabaseException, CantHandleResourceTypeException, ResourceException, NoSuchVersionException {
		notNull(resource, "resource");
		notNull(version, "version");
		ResourceExtension extension = config.getExtension(resource.getType());
		try {
			if (!hasVersion(resource.getId(), version)) {
				throw new NoSuchVersionException(version);
			}
			VersionedResourceData vrd = getDAO().doRetrieve(new Index(resource,version), false).getVersionedResourceData();
			vrd = extension.load(vrd,resource);
			return vrd;
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (NullPointerException e) {
			return null;
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		}
	}

	public boolean hasVersion(long resourceId, ResourceVersion version)
			throws DatabaseException {
		try {
			return getDAO().hasVersion(resourceId, version);
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		} 
	}
	
	public void save(Resource resource) throws DatabaseException, CantHandleResourceTypeException, ResourceException {
		notNull(resource,"resource");
		if(resource.getVersionedResourceData()== null) {
			return;
		}
		ResourceExtension extension = config.getExtension(resource.getType());
		try {
			VersionedResourceDataIndex next;
			VersionedResourceData newNext = resource.getVersionedResourceData();
			if (!getDAO().hasVersion(resource.getId(), ResourceVersion.NEXT)) {
				next = new VersionedResourceDataIndex(resource,ResourceVersion.NEXT,newNext);
				getDAO().doSave(next);
			} else {
				next = getDAO().doRetrieve(new Index(resource,ResourceVersion.NEXT), false);
				VersionedResourceData oldNext = next.getVersionedResourceData();
				boolean deleteOld = oldNext.getId() != newNext.getId();
				next.setVersionedResourceData(newNext);
				getDAO().doSave(next);
				if (deleteOld) {
					extension.delete(oldNext,resource);
					//TODO: testear que esto no haga nada terrible 
				}
			}
			extension.save(newNext,resource);
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		}
	}

	public void delete(Resource resource, ResourceVersion version)
			throws DatabaseException, CantHandleResourceTypeException, ResourceException {
		notNull(resource, "resource");
		notNull(version, "version");
		ResourceExtension extension = config.getExtension(resource.getType());
		try {
			VersionedResourceDataIndex vrdIndex = getDAO().doRetrieve(new Index(resource,version), false);
			VersionedResourceData vrd = vrdIndex.getVersionedResourceData();
			getDAO().doDelete(vrdIndex);
			extension.delete(vrd,resource);
			factory.flush();
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		}
	}

	public void move(Resource resource, ResourceVersion from, ResourceVersion to)
			throws DatabaseException {
		notNull(resource, "resource");
		notNull(from, "from");
		notNull(to, "to");
		try {
			VersionedResourceDataIndex vrdIndex = getDAO().doRetrieve(new Index(resource,from), false);
			VersionedResourceData vrd = vrdIndex.getVersionedResourceData();
			getDAO().doDelete(vrdIndex);
			// necesitamos hacer flush para que no haya un vrd_id repetido
			factory.flush();
			vrdIndex = new VersionedResourceDataIndex(resource,to,vrd);
			getDAO().doSave(vrdIndex);
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		}
	}

	public void copy(Resource resource, ResourceVersion from, ResourceVersion to)
			throws DatabaseException, CantHandleResourceTypeException, ResourceException {
		notNull(resource, "resource");
		notNull(from, "from");
		notNull(to, "to");
		ResourceExtension extension = config.getExtension(resource.getType());
		try {
			VersionedResourceData fromVRD = getDAO().doRetrieve(new Index(resource,from), false).getVersionedResourceData();
			VersionedResourceData toVRD = (VersionedResourceData)fromVRD.clone();
			VersionedResourceDataIndex vrdIndex;
			if (getDAO().hasVersion(resource.getId(), to)) {
				vrdIndex = getDAO().doRetrieve(new Index(resource,to), false);
				vrdIndex.setVersionedResourceData(toVRD);
			} else {
				vrdIndex = new VersionedResourceDataIndex(resource,to,toVRD);
			}
			extension.save(toVRD,resource);
			getDAO().doSave(vrdIndex);
		} catch (CloneNotSupportedException e) {
			//ESTO NO DEBIERA PASAR
			log.error("ERROR IMPERDONABLE: Todo lo clonado debiera ser clonable!",e);
			throw new RuntimeException(e);
		} catch (HibernateException e) {
			e.printStackTrace();
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		}
	}

	public void fullCopy(Resource resource, Resource newResource)
			throws DatabaseException, CantHandleResourceTypeException, ResourceException {
		notNull(resource, "resource");
		notNull(newResource, "newResource");
		ResourceExtension extension = config.getExtension(resource.getType());
		try {
			for (ResourceVersion version : ResourceVersion.values()) {
				if (getDAO().hasVersion(resource.getId(), version)) { 
					VersionedResourceData vrd = getDAO().doRetrieve(new Index(resource,version), false).getVersionedResourceData();
					VersionedResourceData newVRD = (VersionedResourceData)vrd.clone();
					VersionedResourceDataIndex vrdIndex = new VersionedResourceDataIndex(newResource,version,newVRD);
					extension.save(newVRD,newResource);
					getDAO().doSave(vrdIndex);
				}
			}
			newResource.setVersionedResourceData(resource.getVersionedResourceData());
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
		}
	}
	
	private VersionedResourceDataIndexDAO getDAO() {
		return factory.getVersionedResourceDataIndexDAO();
	}
	
}
