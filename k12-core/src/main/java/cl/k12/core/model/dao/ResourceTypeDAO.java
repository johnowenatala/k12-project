package cl.k12.core.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.ResourceType;

public interface ResourceTypeDAO extends GenericDAO<ResourceType,Integer> {

	public ResourceType findBy(String name, short version);
}

