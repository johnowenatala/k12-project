package cl.k12.core.services;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.exceptions.CoreException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.model.AbstractRegistry;
import cl.k12.core.model.Type;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.impl.DBPopulator;

public class TypesRegistry{

	private GenericTypeRegistry<ResourceType> resourceTypeRegistry;
	
	private GenericTypeRegistry<EmbeddedResourceType> embeddedTypeRegistry;
	
	private DAOFactory factory;
	
	
	public TypesRegistry(
			Collection<Type> types,
			DAOFactory daoFactory,
			DBPopulator dbp) throws DatabaseException, CoreException {
		this.factory = daoFactory;
		List<ResourceType> resourceTypes = new ArrayList<ResourceType>(types.size());
		List<EmbeddedResourceType> embeddedResourceTypes = new ArrayList<EmbeddedResourceType>(types.size());
		for (Type type : types) {
			if (type instanceof ResourceType) {
				resourceTypes.add((ResourceType)type);
			} else if (type instanceof EmbeddedResourceType) {
				embeddedResourceTypes.add((EmbeddedResourceType)type);				
			} else {
				throw new CoreException("Unknown class of contributed type \""+type+"\"");
			}
		}
		resourceTypeRegistry = new GenericTypeRegistry<ResourceType>(resourceTypes,daoFactory.getResourceTypeDAO(),dbp);
		embeddedTypeRegistry = new GenericTypeRegistry<EmbeddedResourceType>(embeddedResourceTypes,daoFactory.getEmbeddedResourceTypeDAO(),dbp);
//		System.out.println("@@@@@@@@@@@@@@@@@@@@@ TYPES REGISTRY @@@@@@@@@@@@@@");
//		for (Type type : types) {
//			System.out.println(type.getId()+": "+type);
//		}

	}	
	
	
	public ResourceType getFullResourceType(ResourceType resourceType) {
		int resourceTypeIndex = resourceTypeRegistry.types.indexOf(resourceType);
		if (resourceTypeIndex == -1) {
			return null;
		}
		return resourceTypeRegistry.types.get(resourceTypeIndex);
	}
	
	public ResourceType getFullResourceType(int resourceTypeId) {
		for (ResourceType type : resourceTypeRegistry.types) {
			if (type.getId() == resourceTypeId) {
				return type;
			}
		}
		return null;
	}
	
	public EmbeddedResourceType getFullEmbeddedResourceType(EmbeddedResourceType resourceType) {
		int resourceTypeIndex = embeddedTypeRegistry.types.indexOf(resourceType);
		if (resourceTypeIndex == -1) {
			return null;
		}
		return embeddedTypeRegistry.types.get(resourceTypeIndex);
	}
	
	public EmbeddedResourceType getFullEmbeddedResourceType(int resourceTypeId) {
		for (EmbeddedResourceType type : embeddedTypeRegistry.types) {
			if (type.getId() == resourceTypeId) {
				return type;
			}
		}
		return null;
	}
	
	private class GenericTypeRegistry<T extends Type> extends AbstractRegistry<T> {
		
		private List<T> types;
		
		public GenericTypeRegistry(List<T> types, GenericDAO<T,Integer> dao, DBPopulator dbp) throws DatabaseException, CoreException {
			super(dao,factory,dbp);
			synchronize(types);
			this.types = types;
			factory.commit();
		}
		@Override
		protected void complete(T sourceElement, T databaseElement) {
			sourceElement.setId(databaseElement.getId());
		}
	}
}
