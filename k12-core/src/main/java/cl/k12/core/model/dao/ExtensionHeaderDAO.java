package cl.k12.core.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.ExtensionHeader;

public interface ExtensionHeaderDAO extends GenericDAO<ExtensionHeader, Integer> {

	public ExtensionHeader findBy(String name, short version);
}
